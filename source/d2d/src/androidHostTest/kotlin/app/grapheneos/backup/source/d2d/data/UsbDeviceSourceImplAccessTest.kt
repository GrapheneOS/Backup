package app.grapheneos.backup.source.d2d.data

import android.app.PendingIntent
import android.hardware.usb.UsbDevice
import app.grapheneos.backup.source.d2d.data.model.AttachedUsbDevice
import app.grapheneos.backup.source.d2d.data.model.PhoneDisconnectedException
import io.mockk.every
import io.mockk.just
import io.mockk.runs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlinx.coroutines.async
import kotlinx.coroutines.test.runTest
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
internal class UsbDeviceSourceImplAccessTest {
    private val attached = mutableListOf<AttachedUsbDevice>()

    private val deviceNotFound = IllegalArgumentException("device ${pixel.id.path} is not found.")

    private val promptAnswers = mutableListOf<PendingIntent>()

    private val usbManager = usbManagerWith(attached = attached).also { manager ->
        every { manager.requestPermission(any<UsbDevice>(), capture(promptAnswers)) } just runs
    }

    @Test
    fun hasAccess_androidAllowsDevice_returnsTrue() {
        attached += listOf(galaxy, pixel)
        every {
            usbManager.hasPermission(
                match<UsbDevice> { device -> device.deviceName == pixel.id.path },
            )
        } returns true

        runTest {
            val source = createUsbDeviceSource(usbManager = usbManager)

            assertEquals(expected = true, actual = source.hasAccess(id = pixel.id))
        }
    }

    @Test
    fun hasAccess_androidWouldAskUser_returnsFalse() {
        attached += pixel
        every { usbManager.hasPermission(any<UsbDevice>()) } returns false

        runTest {
            val source = createUsbDeviceSource(usbManager = usbManager)

            assertEquals(expected = false, actual = source.hasAccess(id = pixel.id))
        }
    }

    @Test
    fun hasAccess_deviceLeft_returnsFalse() {
        runTest {
            val source = createUsbDeviceSource(usbManager = usbManager)

            assertEquals(expected = false, actual = source.hasAccess(id = pixel.id))
        }
    }

    @Test
    fun requestAccess_userAllows_returnsTrue() {
        attached += pixel

        runTest {
            val access =
                async {
                    createUsbDeviceSource(usbManager = usbManager).requestAccess(id = pixel.id)
                }
            testScheduler.runCurrent()
            promptAnswers[0].answerPrompt(granted = true)

            assertEquals(expected = true, actual = access.await())
        }
    }

    @Test
    fun requestAccess_userDenies_returnsFalse() {
        attached += pixel

        runTest {
            val access =
                async {
                    createUsbDeviceSource(usbManager = usbManager).requestAccess(id = pixel.id)
                }
            testScheduler.runCurrent()
            promptAnswers[0].answerPrompt(granted = false)

            assertEquals(expected = false, actual = access.await())
        }
    }

    @Test
    fun requestAccess_userAllowsDevicePluggedInAgain_returnsTrue() {
        val pluggedInAgain = pixel.withDepartureCount(count = 1)
        attached += pixel

        runTest {
            val access = async {
                createUsbDeviceSource(usbManager = usbManager).requestAccess(id = pluggedInAgain.id)
            }
            testScheduler.runCurrent()
            promptAnswers[0].answerPrompt(granted = true)

            assertEquals(expected = true, actual = access.await())
        }
    }

    @Test
    fun requestAccess_deviceLeavesWhilePromptIsOpen_throws() {
        attached += pixel

        runTest {
            val access = async {
                assertFailsWith<PhoneDisconnectedException> {
                    createUsbDeviceSource(usbManager = usbManager).requestAccess(id = pixel.id)
                }
            }
            testScheduler.runCurrent()
            attached -= pixel
            promptAnswers[0].answerPrompt(granted = false)

            access.await()
        }
    }

    @Test
    fun requestAccess_deviceAlreadyLeft_throws() {
        runTest {
            assertFailsWith<PhoneDisconnectedException> {
                createUsbDeviceSource(usbManager = usbManager).requestAccess(id = pixel.id)
            }
        }
    }

    @Test
    fun requestAccess_deviceLeavesBeforePromptOpens_throws() {
        attached += pixel
        every { usbManager.requestPermission(any<UsbDevice>(), any()) } throws deviceNotFound

        runTest {
            assertFailsWith<PhoneDisconnectedException> {
                createUsbDeviceSource(usbManager = usbManager).requestAccess(id = pixel.id)
            }
        }
    }

    @Test
    fun requestAccess_deviceLeavesBeforePromptOpens_stopsListening() {
        attached += pixel
        every { usbManager.requestPermission(any<UsbDevice>(), any()) } throws deviceNotFound

        runTest {
            assertFailsWith<PhoneDisconnectedException> {
                createUsbDeviceSource(usbManager = usbManager).requestAccess(id = pixel.id)
            }
        }

        assertEquals(expected = emptyList(), actual = shadowOf(application).registeredReceivers)
    }

    @Test
    fun requestAccess_answered_stopsListening() {
        attached += pixel

        runTest {
            val access =
                async {
                    createUsbDeviceSource(usbManager = usbManager).requestAccess(id = pixel.id)
                }
            testScheduler.runCurrent()
            promptAnswers[0].answerPrompt(granted = true)
            access.await()
        }

        assertEquals(expected = emptyList(), actual = shadowOf(application).registeredReceivers)
    }
}
