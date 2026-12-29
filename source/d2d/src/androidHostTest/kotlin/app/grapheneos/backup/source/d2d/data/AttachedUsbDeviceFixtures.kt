package app.grapheneos.backup.source.d2d.data

import android.hardware.usb.UsbConstants
import app.grapheneos.backup.source.d2d.data.model.AttachedUsbDevice
import app.grapheneos.backup.source.d2d.data.model.PhoneConnectionEvent
import app.grapheneos.backup.source.d2d.data.model.PhoneId
import app.grapheneos.backup.source.d2d.data.model.SourcePhone
import app.grapheneos.backup.source.d2d.data.model.UsbDeviceId

internal val pixel = AttachedUsbDevice(
    id = UsbDeviceId(path = "/dev/bus/usb/001/002", departureCount = 0),
    vendorId = 0x18D1,
    productId = 0x4EE1,
    interfaceClasses = setOf(UsbConstants.USB_CLASS_STILL_IMAGE),
    streamsAudio = false,
    manufacturerName = "Google",
    productName = "Pixel 6",
)

/** What [pixel] comes back as once it has switched to accessory mode. */
internal val pixelAccessory = pixel.copy(
    id = UsbDeviceId(path = "/dev/bus/usb/001/006", departureCount = 0),
    productId = 0x2D00,
    interfaceClasses = setOf(UsbConstants.USB_CLASS_VENDOR_SPEC),
)

internal val galaxy = AttachedUsbDevice(
    id = UsbDeviceId(path = "/dev/bus/usb/001/003", departureCount = 0),
    vendorId = 0x04E8,
    productId = 0x6860,
    interfaceClasses = setOf(
        UsbConstants.USB_CLASS_STILL_IMAGE,
        UsbConstants.USB_CLASS_COMM,
        UsbConstants.USB_CLASS_CDC_DATA,
    ),
    streamsAudio = false,
    manufacturerName = "SAMSUNG",
    productName = "Galaxy S21",
)

internal val keyboard = AttachedUsbDevice(
    id = UsbDeviceId(path = "/dev/bus/usb/001/004", departureCount = 0),
    vendorId = 0x046D,
    productId = 0xC31C,
    interfaceClasses = setOf(UsbConstants.USB_CLASS_HID),
    streamsAudio = false,
    manufacturerName = "Logitech",
    productName = "USB Keyboard",
)

internal val headset = AttachedUsbDevice(
    id = UsbDeviceId(path = "/dev/bus/usb/001/005", departureCount = 0),
    vendorId = 0x18D1,
    productId = 0x5033,
    interfaceClasses = setOf(UsbConstants.USB_CLASS_AUDIO, UsbConstants.USB_CLASS_HID),
    streamsAudio = true,
    manufacturerName = "Google",
    productName = "USB-C Headset",
)

internal val midiPhone = pixel.copy(interfaceClasses = setOf(UsbConstants.USB_CLASS_AUDIO))

internal fun AttachedUsbDevice.withDepartureCount(count: Int): AttachedUsbDevice {
    return copy(id = UsbDeviceId(path = id.path, departureCount = count))
}

internal fun phoneIdOf(device: AttachedUsbDevice): PhoneId {
    return PhoneId(value = device.id.value)
}

internal fun discoveryOf(vararg devices: AttachedUsbDevice): PhoneConnectionEvent {
    return PhoneConnectionEvent.Discovery(
        phones = devices.map(::sourcePhoneOf),
    )
}

internal fun sourcePhoneOf(device: AttachedUsbDevice): SourcePhone {
    return SourcePhone(id = phoneIdOf(device), name = device.productName)
}
