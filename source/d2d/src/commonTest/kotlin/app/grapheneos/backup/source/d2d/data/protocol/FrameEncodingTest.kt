package app.grapheneos.backup.source.d2d.data.protocol

import app.grapheneos.backup.source.d2d.data.model.PhoneDisconnectedException
import app.grapheneos.backup.source.d2d.data.protocol.model.Frame
import app.grapheneos.backup.source.d2d.data.protocol.model.FrameType
import app.grapheneos.backup.source.d2d.data.protocol.model.PayloadId
import app.grapheneos.backup.source.d2d.data.protocol.model.ProtocolException
import app.grapheneos.backup.source.d2d.testutil.FakePhoneByteStream
import app.grapheneos.backup.source.d2d.testutil.hexBytes
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.runTest

internal class FrameEncodingTest {
    @Test
    fun encode_controlPacket_putsHeaderSizeAndHeaderFirst() {
        val frame = Frame(
            type = FrameType.CONTROL_PACKET,
            payloadId = PayloadId(value = 1),
            isLast = true,
            payload = hexBytes("0803"),
        )

        assertContentEquals(
            expected = hexBytes("00000008 0801100218012001 0803"),
            actual = frame.encode(),
        )
    }

    @Test
    fun encode_firstPartOfStream_isNotLast() {
        val frame = Frame(
            type = FrameType.STREAM,
            payloadId = PayloadId(value = 7),
            isLast = false,
            payload = hexBytes("aabbcc"),
        )

        assertContentEquals(
            expected = hexBytes("00000008 0802100318002007 aabbcc"),
            actual = frame.encode(),
        )
    }

    @Test
    fun encode_payloadAboveMaximum_isRejected() {
        val frame = Frame(
            type = FrameType.STREAM,
            payloadId = PayloadId(value = 1),
            isLast = true,
            payload = ByteArray(size = 10 * 1024 * 1024 + 1),
        )

        assertFailsWith<IllegalArgumentException> {
            frame.encode()
        }
    }

    @Test
    fun readFrame_firstPartOfStream_returnsEveryValue(): TestResult {
        return runTest {
            val frame = readFrame("00000008 0802100318002007 aabbcc")

            assertEquals(expected = FrameType.STREAM, actual = frame.type)
            assertEquals(expected = PayloadId(value = 7), actual = frame.payloadId)
            assertFalse(frame.isLast)
            assertContentEquals(expected = hexBytes("aabbcc"), actual = frame.payload)
        }
    }

    @Test
    fun readFrame_secondOfTwoFrames_startsAfterTheFirst(): TestResult {
        return runTest {
            val byteStream = FakePhoneByteStream(
                incoming = hexBytes(
                    "00000008 0801100218012001 0803 00000008 0803100018012002",
                ),
            )

            byteStream.readFrame()
            val frame = byteStream.readFrame()

            assertEquals(expected = FrameType.STREAM_ERROR, actual = frame.type)
            assertEquals(expected = PayloadId(value = 2), actual = frame.payloadId)
            assertTrue(frame.isLast)
        }
    }

    // Protobuf takes any number except zero as true.
    @Test
    fun readFrame_lastMarkedWithTwo_isLast(): TestResult {
        return runTest {
            assertTrue(readFrame("00000004 0802 1802").isLast)
        }
    }

    @Test
    fun readFrame_headerWithTypeOnly_hasNoPayload(): TestResult {
        return runTest {
            val frame = readFrame("00000002 0802")

            assertFalse(frame.isLast)
            assertContentEquals(expected = ByteArray(size = 0), actual = frame.payload)
        }
    }

    @Test
    fun readFrame_headerAsLargeAsAllowed_isRead(): TestResult {
        return runTest {
            val frame = readFrame("00000400" + "0801".repeat(n = 512))

            assertEquals(expected = FrameType.CONTROL_PACKET, actual = frame.type)
        }
    }

    @Test
    fun readFrame_headerAboveMaximum_fails(): TestResult {
        return assertInvalid("00000401" + "0801".repeat(n = 511) + "088100")
    }

    // The size would be negative as a signed number.
    @Test
    fun readFrame_largestHeaderSize_fails(): TestResult {
        return assertInvalid("ffffffff")
    }

    @Test
    fun readFrame_payloadAsLargeAsAllowed_isRead(): TestResult {
        return runTest {
            val payload = ByteArray(size = 10 * 1024 * 1024)
            val encoded = Frame(
                type = FrameType.STREAM,
                payloadId = PayloadId(value = 1),
                isLast = true,
                payload = payload,
            ).encode()

            val frame = FakePhoneByteStream(incoming = encoded).readFrame()

            assertEquals(expected = payload.size, actual = frame.payload.size)
        }
    }

    @Test
    fun readFrame_payloadAboveMaximum_fails(): TestResult {
        return assertInvalid("00000007 0802 1081808005")
    }

    @Test
    fun readFrame_negativePayloadSize_fails(): TestResult {
        return assertInvalid("0000000d 0802 10ffffffffffffffffff01")
    }

    @Test
    fun readFrame_unknownType_fails(): TestResult {
        return assertInvalid("00000002 0804")
    }

    @Test
    fun readFrame_missingType_fails(): TestResult {
        return assertInvalid("00000002 1801")
    }

    @Test
    fun readFrame_phoneLeavesInsidePayload_reportsIt(): TestResult {
        return runTest {
            assertFailsWith<PhoneDisconnectedException> {
                readFrame("00000004 08021003 aabb")
            }
        }
    }

    private fun assertInvalid(hex: String): TestResult {
        return runTest {
            assertFailsWith<ProtocolException> {
                readFrame(hex)
            }
        }
    }

    private suspend fun readFrame(hex: String): Frame {
        return FakePhoneByteStream(incoming = hexBytes(hex)).readFrame()
    }
}
