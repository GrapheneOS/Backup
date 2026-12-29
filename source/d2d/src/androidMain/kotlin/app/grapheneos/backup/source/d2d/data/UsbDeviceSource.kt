package app.grapheneos.backup.source.d2d.data

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.usb.UsbConstants
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbInterface
import android.hardware.usb.UsbManager
import android.util.Log
import app.grapheneos.backup.source.d2d.data.model.AccessoryModeException
import app.grapheneos.backup.source.d2d.data.model.AttachedUsbDevice
import app.grapheneos.backup.source.d2d.data.model.PhoneDisconnectedException
import app.grapheneos.backup.source.d2d.data.model.UsbDeviceId
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.runningFold
import kotlinx.coroutines.withContext

private const val TAG = "UsbDeviceSource"

private const val AUDIO_STREAMING_SUBCLASS = 2

public interface UsbDeviceSource {
    /** Starts with the devices attached now and lists all of them again after every change. */
    public fun observeDevices(): Flow<List<AttachedUsbDevice>>

    /**
     * Asks the user to let the app use the device and returns whether it may. Android doesn't ask
     * again about a device that the app may already use. Never returns when Android closes its
     * prompt without an answer, or drops the request because the prompt of another app is open.
     *
     * @throws PhoneDisconnectedException when the device is gone by the time the prompt closes.
     */
    public suspend fun requestAccess(id: UsbDeviceId): Boolean

    /**
     * Whether the app may use the device already, as when the user chose "Always allow" for it
     * earlier. False for a device that is gone.
     */
    public suspend fun hasAccess(id: UsbDeviceId): Boolean

    /**
     * Asks a phone to switch to accessory mode, in which Android phones talk to an app on the other
     * end of the cable. The app must already have access to it. A phone that agrees leaves the cable
     * and comes back as another device, with a new id and the vendor and product ids of the mode.
     *
     * @throws AccessoryModeException when the device is gone, when Android can't open it, or when it
     * refuses, leaves or stops answering while it is asked.
     */
    public suspend fun startAccessoryMode(id: UsbDeviceId)
}

public class UsbDeviceSourceImpl(
    private val context: Context,
    private val usbManager: UsbManager,
    private val ioDispatcher: CoroutineDispatcher,
) : UsbDeviceSource {
    private val permissionAction = "${context.packageName}.USB_PERMISSION"

    override fun observeDevices(): Flow<List<AttachedUsbDevice>> {
        val changes = callbackFlow<Intent?> {
            val receiver = broadcastReceiver { intent -> trySend(intent) }
            val filter = IntentFilter().apply {
                addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED)
                addAction(UsbManager.ACTION_USB_DEVICE_DETACHED)
            }

            context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
            // Reads the list again, in case a device came before the receiver was registered.
            trySend(null)

            awaitClose { context.unregisterReceiver(receiver) }
        }

        return changes
            .buffer(capacity = Channel.UNLIMITED)
            .runningFold(initial = emptyMap(), operation = Map<String, Int>::withDeparture)
            .map { departureCounts -> readDevices(departureCounts = departureCounts) }
            .distinctUntilChanged()
            .flowOn(ioDispatcher)
    }

    override suspend fun requestAccess(id: UsbDeviceId): Boolean {
        return withContext(ioDispatcher) {
            val device = usbManager.deviceList[id.path] ?: throw PhoneDisconnectedException()
            val granted = askUser(device = device, id = id)

            // Android closes the prompt of a device that leaves and answers "denied" for the user.
            if (id.path !in usbManager.deviceList) {
                throw PhoneDisconnectedException()
            }

            granted
        }
    }

    override suspend fun hasAccess(id: UsbDeviceId): Boolean {
        return withContext(ioDispatcher) {
            usbManager.deviceList[id.path]?.let(usbManager::hasPermission) ?: false
        }
    }

    override suspend fun startAccessoryMode(id: UsbDeviceId) {
        withContext(ioDispatcher) {
            val device = usbManager.deviceList[id.path]

            if (device == null || !openAndRequestAccessoryMode(device = device)) {
                throw AccessoryModeException()
            }
        }
    }

    // The map that Android returns has no order, and a list on the screen must not jump around.
    private fun readDevices(departureCounts: Map<String, Int>): List<AttachedUsbDevice> {
        return usbManager.deviceList.values
            .map { device ->
                device.toAttachedUsbDevice(
                    departureCount = departureCounts[device.deviceName] ?: 0,
                )
            }
            .sortedBy { device -> device.id.value }
    }

    private fun openAndRequestAccessoryMode(device: UsbDevice): Boolean {
        val connection = usbManager.openDevice(device)

        if (connection == null) {
            Log.w(TAG, "Android can't open the device")
            return false
        }

        return try {
            connection.requestAccessoryMode()
        } finally {
            connection.close()
        }
    }

    private suspend fun askUser(device: UsbDevice, id: UsbDeviceId): Boolean {
        val answers = Channel<Intent>(Channel.UNLIMITED)
        val receiver = broadcastReceiver { intent -> answers.trySend(intent) }

        context.registerReceiver(
            receiver,
            IntentFilter(permissionAction),
            Context.RECEIVER_NOT_EXPORTED,
        )

        try {
            var answer: Intent

            // Android shows one prompt at a time and drops a request made while an older prompt is
            // open. If the older one is about this device, its answer counts. If it is about
            // another device, its answer means that it has closed, so ask again.
            do {
                showPrompt(device = device, id = id)
                answer = answers.receive()
            } while (answer.identifier != id.value)

            return answer.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false)
        } finally {
            context.unregisterReceiver(receiver)
        }
    }

    private fun showPrompt(device: UsbDevice, id: UsbDeviceId) {
        val answer = Intent(permissionAction)
            .setPackage(context.packageName)
            .setIdentifier(id.value)
        // Mutable, because Android adds the user's answer to it.
        val flags = PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_ONE_SHOT
        val pendingAnswer = PendingIntent.getBroadcast(context, 0, answer, flags)

        try {
            usbManager.requestPermission(device, pendingAnswer)
        } catch (_: IllegalArgumentException) {
            // Android no longer knows the device.
            throw PhoneDisconnectedException()
        }
    }
}

private fun broadcastReceiver(onReceive: (Intent) -> Unit): BroadcastReceiver {
    return object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            onReceive(intent)
        }
    }
}

private fun Map<String, Int>.withDeparture(broadcast: Intent?): Map<String, Int> {
    val departed = broadcast
        ?.takeIf { intent -> intent.action == UsbManager.ACTION_USB_DEVICE_DETACHED }
        ?.getParcelableExtra(UsbManager.EXTRA_DEVICE, UsbDevice::class.java)

    return when (departed) {
        null -> this

        else -> {
            val path = departed.deviceName
            val departureCount = (this[path] ?: 0) + 1

            this + (path to departureCount)
        }
    }
}

private fun UsbInterface.streamsAudio(): Boolean {
    return when (interfaceClass) {
        UsbConstants.USB_CLASS_AUDIO -> interfaceSubclass == AUDIO_STREAMING_SUBCLASS
        else -> false
    }
}

private fun UsbDevice.toAttachedUsbDevice(departureCount: Int): AttachedUsbDevice {
    val interfaces = (0 until interfaceCount).map(this::getInterface)

    return AttachedUsbDevice(
        id = UsbDeviceId(path = deviceName, departureCount = departureCount),
        vendorId = vendorId,
        productId = productId,
        interfaceClasses = interfaces.map(UsbInterface::getInterfaceClass).toSet(),
        streamsAudio = interfaces.any(UsbInterface::streamsAudio),
        manufacturerName = manufacturerName,
        productName = productName,
    )
}
