package app.grapheneos.backup.source.d2d.data

import android.content.Intent
import android.hardware.usb.UsbManager
import app.cash.turbine.test
import app.grapheneos.backup.source.d2d.data.model.AttachedUsbDevice
import io.mockk.every
import io.mockk.spyk
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
internal class UsbDeviceSourceImplDevicesTest {
    private val attached = mutableListOf<AttachedUsbDevice>()

    private val usbManager = usbManagerWith(attached = attached)

    @Test
    fun observeDevices_devicesAttached_startsWithThemInOrder() {
        attached += listOf(keyboard, pixel, galaxy)

        runTest {
            createUsbDeviceSource(usbManager = usbManager).observeDevices().test {
                assertEquals(expected = listOf(pixel, galaxy, keyboard), actual = awaitItem())
            }
        }
    }

    @Test
    fun observeDevices_headset_listsItAsStreamingAudio() {
        attached += headset

        runTest {
            createUsbDeviceSource(usbManager = usbManager).observeDevices().test {
                assertEquals(expected = listOf(headset), actual = awaitItem())
            }
        }
    }

    @Test
    fun observeDevices_phoneUsedAsMidiDevice_listsItAsNotStreamingAudio() {
        attached += midiPhone

        runTest {
            createUsbDeviceSource(usbManager = usbManager).observeDevices().test {
                assertEquals(expected = listOf(midiPhone), actual = awaitItem())
            }
        }
    }

    @Test
    fun observeDevices_deviceAttached_listsItToo() {
        attached += pixel

        runTest {
            createUsbDeviceSource(usbManager = usbManager).observeDevices().test {
                skipItems(count = 1)

                attached += galaxy
                broadcast(action = UsbManager.ACTION_USB_DEVICE_ATTACHED, device = galaxy)

                assertEquals(expected = listOf(pixel, galaxy), actual = awaitItem())
            }
        }
    }

    @Test
    fun observeDevices_deviceAttachedBeforeReceiverIsRegistered_listsIt() {
        runTest {
            val context = spyk(application) {
                every { registerReceiver(any(), any(), any()) } answers {
                    // A list requested before the registration is read here, while the device is
                    // still missing. Without this call it would be read later, with the device.
                    testScheduler.runCurrent()
                    attached += pixel

                    callOriginal()
                }
            }
            val source = createUsbDeviceSource(usbManager = usbManager, context = context)

            source.observeDevices().test {
                testScheduler.runCurrent()

                assertEquals(expected = listOf(pixel), actual = expectMostRecentItem())
            }
        }
    }

    @Test
    fun observeDevices_deviceDetached_leavesItOut() {
        attached += listOf(pixel, galaxy)

        runTest {
            createUsbDeviceSource(usbManager = usbManager).observeDevices().test {
                skipItems(count = 1)

                attached -= pixel
                broadcast(action = UsbManager.ACTION_USB_DEVICE_DETACHED, device = pixel)

                assertEquals(expected = listOf(galaxy), actual = awaitItem())
            }
        }
    }

    // Android delivers both broadcasts at once when the app comes back from the background.
    @Test
    fun observeDevices_devicePluggedInAgainUnnoticed_listsItWithNewId() {
        attached += pixel

        runTest {
            createUsbDeviceSource(usbManager = usbManager).observeDevices().test {
                skipItems(count = 1)

                broadcastReplug(device = pixel)

                assertEquals(
                    expected = listOf(pixel.withDepartureCount(count = 1)),
                    actual = awaitItem(),
                )
            }
        }
    }

    @Test
    fun observeDevices_devicePluggedInAgainTwice_listsItWithNewIdEachTime() {
        attached += pixel

        runTest {
            createUsbDeviceSource(usbManager = usbManager).observeDevices().test {
                skipItems(count = 1)

                broadcastReplug(device = pixel)
                skipItems(count = 1)
                broadcastReplug(device = pixel)

                assertEquals(
                    expected = listOf(pixel.withDepartureCount(count = 2)),
                    actual = awaitItem(),
                )
            }
        }
    }

    @Test
    fun observeDevices_collectionEnds_stopsListening() {
        runTest {
            createUsbDeviceSource(usbManager = usbManager).observeDevices().test {
                skipItems(count = 1)
            }
        }

        assertEquals(expected = emptyList(), actual = shadowOf(application).registeredReceivers)
    }

    private fun broadcastReplug(device: AttachedUsbDevice) {
        broadcast(action = UsbManager.ACTION_USB_DEVICE_DETACHED, device = device)
        broadcast(action = UsbManager.ACTION_USB_DEVICE_ATTACHED, device = device)
    }

    private fun broadcast(action: String, device: AttachedUsbDevice) {
        val intent = Intent(action).putExtra(UsbManager.EXTRA_DEVICE, usbDeviceOf(device))

        application.sendBroadcast(intent)
        deliverBroadcasts()
    }
}
