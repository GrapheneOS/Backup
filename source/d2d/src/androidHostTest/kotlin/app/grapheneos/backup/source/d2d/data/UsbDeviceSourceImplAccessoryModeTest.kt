package app.grapheneos.backup.source.d2d.data

import android.hardware.usb.UsbDeviceConnection
import app.grapheneos.backup.source.d2d.data.model.AccessoryModeException
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.verify
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

// A request reads from the device or writes to it, and is one that a vendor defines.
private const val VENDOR_IN = 0xC0
private const val VENDOR_OUT = 0x40

private const val GET_PROTOCOL = 51
private const val SEND_STRING = 52
private const val START = 53

// What the API returns when the device refuses a request, doesn't answer or has left.
private const val TRANSFER_FAILED = -1

@RunWith(RobolectricTestRunner::class)
internal class UsbDeviceSourceImplAccessoryModeTest {
    private val attached = mutableListOf(galaxy, pixel)

    private val sentRequests = mutableListOf<SentRequest>()

    private var protocolVersion: ByteArray? = byteArrayOf(2, 0)
    private var refusedRequest: Int? = null

    private val connection = mockk<UsbDeviceConnection> {
        // The value of these requests is always 0, and a timeout of 0 would mean no limit.
        every { controlTransfer(any(), any(), 0, any(), any(), any(), more(0)) } answers {
            answerRequest(
                requestType = arg(n = 0),
                request = arg(n = 1),
                index = arg(n = 3),
                data = arg(n = 4),
                length = arg(n = 5),
            )
        }
        every { close() } just runs
    }

    private val usbManager = usbManagerWith(attached = attached).also { manager ->
        every {
            manager.openDevice(match { device -> device.deviceName == pixel.id.path })
        } returns connection
    }

    @Test
    fun startAccessoryMode_phoneSupportsIt_sendsTextsThenStarts() {
        startAccessoryMode()

        assertEquals(
            expected = listOf(
                SentRequest(request = SEND_STRING, index = 0, text = "Google, Inc.\u0000"),
                SentRequest(request = SEND_STRING, index = 1, text = "DeviceMigration\u0000"),
                SentRequest(request = SEND_STRING, index = 2, text = "Data Transfer Tool\u0000"),
                SentRequest(request = SEND_STRING, index = 3, text = "39842\u0000"),
                SentRequest(
                    request = SEND_STRING,
                    index = 4,
                    text = "https://g.co/datatransferhelp\u0000",
                ),
                SentRequest(request = SEND_STRING, index = 5, text = "0000000012345678\u0000"),
                SentRequest(request = START, index = 0, text = ""),
            ),
            actual = sentRequests,
        )
    }

    @Test
    fun startAccessoryMode_phoneSupportsIt_closesConnection() {
        startAccessoryMode()

        verify(exactly = 1) { connection.close() }
    }

    @Test
    fun startAccessoryMode_deviceRefusesProtocolRequest_sendsNothingAndThrows() {
        protocolVersion = null

        assertFailsWith<AccessoryModeException> { startAccessoryMode() }

        assertEquals(expected = emptyList(), actual = sentRequests)
    }

    @Test
    fun startAccessoryMode_deviceSupportsNoVersion_sendsNothingAndThrows() {
        protocolVersion = byteArrayOf(0, 0)

        assertFailsWith<AccessoryModeException> { startAccessoryMode() }

        assertEquals(expected = emptyList(), actual = sentRequests)
    }

    @Test
    fun startAccessoryMode_deviceRefusesText_throwsWithoutStarting() {
        refusedRequest = SEND_STRING

        assertFailsWith<AccessoryModeException> { startAccessoryMode() }

        assertTrue(actual = sentRequests.none { sent -> sent.request == START })
    }

    @Test
    fun startAccessoryMode_deviceRefusesStart_throws() {
        refusedRequest = START

        assertFailsWith<AccessoryModeException> { startAccessoryMode() }
    }

    @Test
    fun startAccessoryMode_deviceRefuses_closesConnection() {
        protocolVersion = null

        assertFailsWith<AccessoryModeException> { startAccessoryMode() }

        verify(exactly = 1) { connection.close() }
    }

    @Test
    fun startAccessoryMode_deviceCannotBeOpened_throws() {
        every { usbManager.openDevice(any()) } returns null

        assertFailsWith<AccessoryModeException> { startAccessoryMode() }
    }

    @Test
    fun startAccessoryMode_deviceLeft_throws() {
        attached.clear()

        assertFailsWith<AccessoryModeException> { startAccessoryMode() }
    }

    private fun startAccessoryMode() {
        runTest {
            createUsbDeviceSource(usbManager = usbManager).startAccessoryMode(id = pixel.id)
        }
    }

    private fun answerRequest(
        requestType: Int,
        request: Int,
        index: Int,
        data: ByteArray,
        length: Int,
    ): Int {
        val version = protocolVersion

        return when {
            request == refusedRequest -> TRANSFER_FAILED

            requestType == VENDOR_OUT -> {
                sentRequests += SentRequest(
                    request = request,
                    index = index,
                    text = data.decodeToString(endIndex = length),
                )
                length
            }

            requestType != VENDOR_IN || request != GET_PROTOCOL || version == null -> {
                TRANSFER_FAILED
            }

            else -> {
                version.copyInto(destination = data, endIndex = length)
                length
            }
        }
    }
}

private data class SentRequest(
    val request: Int,
    val index: Int,
    val text: String,
)
