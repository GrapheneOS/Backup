package app.grapheneos.backup.source.d2d.data

import android.hardware.usb.UsbConstants
import app.grapheneos.backup.source.d2d.data.model.AttachedUsbDevice
import app.grapheneos.backup.source.d2d.data.model.PhoneId
import app.grapheneos.backup.source.d2d.data.model.SourcePhone

private const val APPLE_VENDOR_ID = 0x05AC

// Phones of every brand use this vendor id in accessory mode.
private const val GOOGLE_VENDOR_ID = 0x18D1

// The second one is for a phone with USB debugging turned on. The other ids of accessory mode are for
// audio, which the app doesn't ask for.
private val ACCESSORY_PRODUCT_IDS = setOf(0x2D00, 0x2D01)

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
internal fun AttachedUsbDevice.canBePhone(): Boolean {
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

internal fun AttachedUsbDevice.isInAccessoryMode(): Boolean {
    return vendorId == GOOGLE_VENDOR_ID && productId in ACCESSORY_PRODUCT_IDS
}

internal fun AttachedUsbDevice.toPhoneId(): PhoneId {
    return PhoneId(value = id.value)
}

internal fun AttachedUsbDevice.toSourcePhone(): SourcePhone {
    val names = listOfNotNull(productName, manufacturerName).map(String::withoutHiddenCharacters)

    return SourcePhone(
        id = toPhoneId(),
        name = names.firstOrNull(String::isNotEmpty),
    )
}

private fun String.withoutHiddenCharacters(): String {
    return filterNot { character -> character.category in HIDDEN_CHARACTER_CATEGORIES }.trim()
}
