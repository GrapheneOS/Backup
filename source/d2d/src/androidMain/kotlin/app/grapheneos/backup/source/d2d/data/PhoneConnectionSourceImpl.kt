package app.grapheneos.backup.source.d2d.data

import android.hardware.usb.UsbConstants
import app.grapheneos.backup.source.d2d.data.model.AttachedUsbDevice
import app.grapheneos.backup.source.d2d.data.model.PhoneConnectionEvent
import app.grapheneos.backup.source.d2d.data.model.PhoneDisconnectedException
import app.grapheneos.backup.source.d2d.data.model.PhoneId
import app.grapheneos.backup.source.d2d.data.model.SourcePhone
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

private const val APPLE_VENDOR_ID = 0x05AC

// The class of the device that a USB-C dock or adapter adds to describe itself.
private const val USB_CLASS_BILLBOARD = 0x11

private val NON_PHONE_INTERFACE_CLASSES = setOf(
    UsbConstants.USB_CLASS_HID,
    UsbConstants.USB_CLASS_PRINTER,
    UsbConstants.USB_CLASS_MASS_STORAGE,
    UsbConstants.USB_CLASS_CSCID,
    UsbConstants.USB_CLASS_WIRELESS_CONTROLLER,
    USB_CLASS_BILLBOARD,
)

// A device writes its own name, so it may hold characters that break the line or reorder the text.
private val HIDDEN_CHARACTER_CATEGORIES = setOf(
    CharCategory.CONTROL,
    CharCategory.FORMAT,
    CharCategory.LINE_SEPARATOR,
    CharCategory.PARAGRAPH_SEPARATOR,
)

// Without a permission no device says that it is a phone, so only those that clearly are something
// else, such as a keyboard, a drive or a headset, are left out. A phone used as a MIDI device has
// audio interfaces too, but none that streams sound.
private fun AttachedUsbDevice.canBePhone(): Boolean {
    return when {
        // An iPhone can't be copied from yet.
        vendorId == APPLE_VENDOR_ID -> false

        // Android refuses access to a webcam, or a phone used as one, without asking the user,
        // because the app may not use the camera.
        UsbConstants.USB_CLASS_VIDEO in interfaceClasses -> false

        streamsAudio -> false

        // No phone is known to come without interfaces, but a device without them may still be one.
        // `containsAll` is true for an empty set, so the check below would leave the device out.
        interfaceClasses.isEmpty() -> true

        else -> !NON_PHONE_INTERFACE_CLASSES.containsAll(interfaceClasses)
    }
}

private fun AttachedUsbDevice.toSourcePhone(): SourcePhone {
    val names = listOfNotNull(productName, manufacturerName).map(String::withoutHiddenCharacters)

    return SourcePhone(
        id = PhoneId(value = id.value),
        name = names.firstOrNull(String::isNotEmpty),
    )
}

private fun String.withoutHiddenCharacters(): String {
    return filterNot { character -> character.category in HIDDEN_CHARACTER_CATEGORIES }.trim()
}
