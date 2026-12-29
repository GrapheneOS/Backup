package app.grapheneos.backup.source.d2d.data

import android.hardware.usb.UsbConstants
import android.hardware.usb.UsbDeviceConnection
import android.util.Log

private const val TAG = "AccessoryMode"

// The requests of Android Open Accessory, which an Android phone answers in any USB mode:
// https://source.android.com/docs/core/interaction/accessories/aoa
private const val REQUEST_GET_PROTOCOL = 51
private const val REQUEST_SEND_STRING = 52
private const val REQUEST_START = 53

private const val PROTOCOL_VERSION_SIZE = 2

// A phone answers within milliseconds. The limit is for a device that hangs.
private const val REQUEST_TIMEOUT_MS = 5_000

// Manufacturer, model, description, version, web address and serial number, in the order of their
// indexes in the protocol. They are the ones that Google's Data Restore Tool sends, the app
// com.google.android.apps.restore: Google Play services on the other phone offers its data only to
// an accessory with this manufacturer, model and version.
private val ACCESSORY_STRINGS = listOf(
    "Google, Inc.",
    "DeviceMigration",
    "Data Transfer Tool",
    "39842",
    "https://g.co/datatransferhelp",
    "0000000012345678",
)

/** Returns whether the phone agreed. It then leaves the cable and comes back in accessory mode. */
internal fun UsbDeviceConnection.requestAccessoryMode(): Boolean {
    val readyToStart = supportsAccessoryMode() && sendAccessoryStrings()
    val started =
        readyToStart && send(request = REQUEST_START, index = 0, data = ByteArray(size = 0))

    if (started) {
        Log.i(TAG, "The phone agreed to switch to accessory mode")
    }

    return started
}

private fun UsbDeviceConnection.supportsAccessoryMode(): Boolean {
    val version = ByteArray(size = PROTOCOL_VERSION_SIZE)
    val answered = transfer(
        direction = UsbConstants.USB_DIR_IN,
        request = REQUEST_GET_PROTOCOL,
        index = 0,
        data = version,
    )

    // Version 0 means that the phone doesn't support accessories.
    val supported = version.any { byte -> byte != 0.toByte() }

    if (answered && !supported) {
        Log.w(TAG, "The device doesn't support accessory mode")
    }

    return answered && supported
}

private fun UsbDeviceConnection.sendAccessoryStrings(): Boolean {
    return ACCESSORY_STRINGS.withIndex().all { (index, text) ->
        // The protocol wants a zero byte at the end of each text.
        send(request = REQUEST_SEND_STRING, index = index, data = text.encodeToByteArray() + 0)
    }
}

private fun UsbDeviceConnection.send(request: Int, index: Int, data: ByteArray): Boolean {
    return transfer(
        direction = UsbConstants.USB_DIR_OUT,
        request = request,
        index = index,
        data = data,
    )
}

private fun UsbDeviceConnection.transfer(
    direction: Int,
    request: Int,
    index: Int,
    data: ByteArray,
): Boolean {
    val transferred = controlTransfer(
        direction or UsbConstants.USB_TYPE_VENDOR,
        request,
        0,
        index,
        data,
        data.size,
        REQUEST_TIMEOUT_MS,
    )

    if (transferred != data.size) {
        Log.w(TAG, "Request $request with index $index failed: $transferred")
    }

    return transferred == data.size
}
