package app.grapheneos.backup.source.d2d.data.model

/**
 * @property interfaceClasses the USB class codes of its interfaces, such as 3 for a keyboard.
 * @property streamsAudio whether it plays or records sound, unlike a phone used as a MIDI device.
 */
public data class AttachedUsbDevice(
    val id: UsbDeviceId,
    val vendorId: Int,
    val productId: Int,
    val interfaceClasses: Set<Int>,
    val streamsAudio: Boolean,
    val manufacturerName: String?,
    val productName: String?,
)
