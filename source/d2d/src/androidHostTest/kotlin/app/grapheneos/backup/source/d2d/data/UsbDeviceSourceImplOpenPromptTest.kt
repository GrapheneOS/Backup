package app.grapheneos.backup.source.d2d.data

import android.app.PendingIntent
import android.hardware.usb.UsbDevice
import app.grapheneos.backup.source.d2d.data.model.AttachedUsbDevice
import io.mockk.every
import io.mockk.just
import io.mockk.runs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.async
import kotlinx.coroutines.test.runTest
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** An older prompt is still open when the app asks for access. */
@RunWith(RobolectricTestRunner::class)
internal class UsbDeviceSourceImplOpenPromptTest {
    private val attached = mutableListOf<AttachedUsbDevice>()

    private val promptAnswers = mutableListOf<PendingIntent>()

    private val usbManager = usbManagerWith(attached = attached).also { manager ->
        every { manager.requestPermission(any<UsbDevice>(), capture(promptAnswers)) } just runs
    }

    // Android drops the second request while the first prompt is open, so only the third one,
    // made once that prompt has closed, shows a prompt of its own.
    @Test
    fun requestAccess_promptForOtherDeviceOpen_asksAgainOnceItCloses() {
        attached += listOf(pixel, galaxy)

        runTest {
            val source = createUsbDeviceSource(usbManager = usbManager)
            val abandoned = async { source.requestAccess(id = pixel.id) }
            testScheduler.runCurrent()
            abandoned.cancel()

            val access = async { source.requestAccess(id = galaxy.id) }
            testScheduler.runCurrent()
            promptAnswers[0].answerPrompt(granted = true)
            testScheduler.runCurrent()
            promptAnswers[2].answerPrompt(granted = false)

            assertEquals(expected = false, actual = access.await())
        }
    }

    // The older prompt asked about the phone before it was plugged in again, so its answer says
    // nothing about the phone now. It can be the "denied" that Android sends when a device leaves.
    @Test
    fun requestAccess_promptFromBeforeReplugOpen_ignoresItsAnswer() {
        val pluggedInAgain = pixel.withDepartureCount(count = 1)
        attached += pixel

        runTest {
            val source = createUsbDeviceSource(usbManager = usbManager)
            val abandoned = async { source.requestAccess(id = pixel.id) }
            testScheduler.runCurrent()
            abandoned.cancel()

            val access = async { source.requestAccess(id = pluggedInAgain.id) }
            testScheduler.runCurrent()
            promptAnswers[0].answerPrompt(granted = false)
            testScheduler.runCurrent()
            promptAnswers[2].answerPrompt(granted = true)

            assertEquals(expected = true, actual = access.await())
        }
    }

    @Test
    fun requestAccess_promptForSameDeviceOpen_takesItsAnswer() {
        attached += pixel

        runTest {
            val source = createUsbDeviceSource(usbManager = usbManager)
            val abandoned = async { source.requestAccess(id = pixel.id) }
            testScheduler.runCurrent()
            abandoned.cancel()

            val access = async { source.requestAccess(id = pixel.id) }
            testScheduler.runCurrent()
            promptAnswers[0].answerPrompt(granted = false)

            assertEquals(expected = false, actual = access.await())
        }
    }
}
