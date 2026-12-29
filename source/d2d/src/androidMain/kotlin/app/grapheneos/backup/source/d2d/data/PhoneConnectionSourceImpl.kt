package app.grapheneos.backup.source.d2d.data

import app.grapheneos.backup.source.d2d.data.model.AttachedUsbDevice
import app.grapheneos.backup.source.d2d.data.model.PhoneConnectionEvent
import app.grapheneos.backup.source.d2d.data.model.PhoneDisconnectedException
import app.grapheneos.backup.source.d2d.data.model.PhoneId
import app.grapheneos.backup.source.d2d.data.model.UsbDeviceId
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.channels.SendChannel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.dropWhile
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.receiveAsFlow

/** Can't start the copy on the phone yet, so nothing follows a granted permission. */
public class PhoneConnectionSourceImpl(
    private val usbDeviceSource: UsbDeviceSource,
) : PhoneConnectionSource {
    // Belongs to the newest collector: a Connect screen that is closing still collects while the
    // next one is already open, and must not take its requests.
    @Volatile
    private var permissionRequests: SendChannel<PhoneId>? = null

    override fun observeEvents(): Flow<PhoneConnectionEvent> {
        return flow {
            val requests = Channel<PhoneId>(Channel.CONFLATED)
            permissionRequests = requests

            emitAll(merge(discoveries(), permissionResults(requests = requests)))
        }
    }

    override fun requestPermission(phoneId: PhoneId) {
        permissionRequests?.trySend(phoneId)
    }

    private fun discoveries(): Flow<PhoneConnectionEvent> {
        return usbDeviceSource.observeDevices()
            .map { devices ->
                devices
                    .filter(AttachedUsbDevice::canBePhone)
                    .map(AttachedUsbDevice::toSourcePhone)
            }
            .distinctUntilChanged()
            .dropWhile { phones -> phones.isEmpty() }
            .map { phones -> PhoneConnectionEvent.Discovery(phones = phones) }
    }

    private fun permissionResults(
        requests: ReceiveChannel<PhoneId>,
    ): Flow<PhoneConnectionEvent> {
        return channelFlow {
            requests.receiveAsFlow().collectLatest { phoneId ->
                try {
                    val granted = usbDeviceSource.requestAccess(
                        id = UsbDeviceId(value = phoneId.value),
                    )

                    send(PhoneConnectionEvent.PermissionResult(id = phoneId, granted = granted))
                } catch (_: PhoneDisconnectedException) {
                    // The next Discovery says that the phone left.
                }
            }
        }
    }
}
