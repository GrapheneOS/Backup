package app.grapheneos.backup.source.d2d.data

import android.app.Application
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.hardware.usb.UsbConstants
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbInterface
import android.hardware.usb.UsbManager
import android.os.Looper
import app.grapheneos.backup.source.d2d.data.model.AttachedUsbDevice
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

private const val AUDIO_STREAMING_SUBCLASS = 2
private const val MIDI_SUBCLASS = 3

internal val application: Application
    get() {
        return RuntimeEnvironment.getApplication()
    }

internal fun TestScope.createUsbDeviceSource(
    usbManager: UsbManager,
    context: Context = application,
): UsbDeviceSource {
    return UsbDeviceSourceImpl(
        context = context,
        usbManager = usbManager,
        ioDispatcher = StandardTestDispatcher(scheduler = testScheduler),
    )
}

/** Lists what [attached] holds at each call, so a test can plug a device in or out. */
internal fun usbManagerWith(attached: List<AttachedUsbDevice>): UsbManager {
    return mockk {
        every { deviceList } answers {
            HashMap(attached.associate { device -> device.id.path to usbDeviceOf(device) })
        }
    }
}

internal fun PendingIntent.answerPrompt(granted: Boolean) {
    val answer = Intent().putExtra(UsbManager.EXTRA_PERMISSION_GRANTED, granted)

    send(application, 0, answer)
    deliverBroadcasts()
}

internal fun deliverBroadcasts() {
    shadowOf(Looper.getMainLooper()).idle()
}

internal fun usbDeviceOf(device: AttachedUsbDevice): UsbDevice {
    val interfaces = device.interfaceClasses.map { code ->
        mockk<UsbInterface> {
            every { interfaceClass } returns code
            every { interfaceSubclass } returns when {
                code == UsbConstants.USB_CLASS_AUDIO && !device.streamsAudio -> MIDI_SUBCLASS
                // Other classes give the same number another meaning: a modem interface has it too.
                else -> AUDIO_STREAMING_SUBCLASS
            }
        }
    }

    return mockk {
        every { deviceName } returns device.id.path
        every { vendorId } returns device.vendorId
        every { productId } returns device.productId
        every { interfaceCount } returns interfaces.size
        every { getInterface(any()) } answers { interfaces[firstArg()] }
        every { manufacturerName } returns device.manufacturerName
        every { productName } returns device.productName
    }
}
