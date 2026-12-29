package app.grapheneos.backup.source.d2d.data.protocol

import app.grapheneos.backup.source.d2d.data.model.PhoneDisconnectedException
import app.grapheneos.backup.source.d2d.data.protocol.model.Frame
import app.grapheneos.backup.source.d2d.data.protocol.model.FrameType
import app.grapheneos.backup.source.d2d.data.protocol.model.IncomingPacket
import app.grapheneos.backup.source.d2d.data.protocol.model.OutgoingPacket
import app.grapheneos.backup.source.d2d.data.protocol.model.PayloadId
import app.grapheneos.backup.source.d2d.data.protocol.model.PhoneErrorException
import app.grapheneos.backup.source.d2d.data.protocol.model.ProtocolException
import app.grapheneos.backup.source.d2d.testutil.FakePhoneByteStream
import app.grapheneos.backup.source.d2d.testutil.hexBytes
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.runTest

private const val MAX_SIZE_BYTES = 4

private val healthReport = Frame(
    type = FrameType.CONTROL_PACKET,
    payloadId = PayloadId(value = 1),
    isLast = true,
    payload = hexBytes("080c"),
)

private val errorPacket = Frame(
    type = FrameType.CONTROL_PACKET,
    payloadId = PayloadId(value = 1),
    isLast = true,
    payload = hexBytes("080d"),
)

// Its payload is a valid packet, so that only the type of the frame can make a test fail.
private val streamError = Frame(
    type = FrameType.STREAM_ERROR,
    payloadId = PayloadId(value = 2),
    isLast = true,
    payload = hexBytes("0804"),
)

internal class MessageExchangeTest {
    @Test
    fun sendStream_afterPacket_getsNextPayloadId(): TestResult {
        return runTest {
            val byteStream = FakePhoneByteStream()
            val exchange = MessageExchange(byteStream = byteStream)

            exchange.sendPacket(packet = OutgoingPacket.SummaryRequest)
            exchange.sendStream(content = hexBytes("aabbcc"))

            assertContentEquals(
                expected = hexBytes(
                    "00000008 0801100218012001 0807 00000008 0802100318012002 aabbcc",
                ),
                actual = byteStream.written,
            )
        }
    }

    @Test
    fun receivePacket_packet_isDecoded(): TestResult {
        return runTest {
            val packet = exchangeReceiving(healthReport).receivePacket()

            assertEquals(expected = IncomingPacket.Other(type = 12), actual = packet)
        }
    }

    // The stream has the bytes of the packet that says that the user agreed.
    @Test
    fun receivePacket_streamThatLooksLikePacket_fails(): TestResult {
        return runTest {
            assertFailsWith<ProtocolException> {
                exchangeReceiving(lastStreamPart("0804")).receivePacket()
            }
        }
    }

    @Test
    fun receivePacket_streamError_fails(): TestResult {
        return runTest {
            assertFailsWith<ProtocolException> {
                exchangeReceiving(streamError).receivePacket()
            }
        }
    }

    @Test
    fun receiveStream_severalFrames_joinsThem(): TestResult {
        return assertStreamReceived(
            expected = "aabbcc",
            streamPart("aa"),
            streamPart("bb"),
            lastStreamPart("cc"),
        )
    }

    @Test
    fun receiveStream_emptyLastFrame_endsIt(): TestResult {
        return assertStreamReceived(
            expected = "aabb",
            streamPart("aabb"),
            lastStreamPart(""),
        )
    }

    @Test
    fun receiveStream_packetsInBetween_skipsThem(): TestResult {
        return assertStreamReceived(
            expected = "aabb",
            healthReport,
            streamPart("aa"),
            healthReport,
            lastStreamPart("bb"),
        )
    }

    @Test
    fun receiveStream_asLargeAsAllowed_isReturned(): TestResult {
        return assertStreamReceived(
            expected = "aabbccdd",
            streamPart("aabbcc"),
            lastStreamPart("dd"),
        )
    }

    @Test
    fun receiveStream_largerThanAllowed_fails(): TestResult {
        return assertStreamFails(
            streamPart("aabbcc"),
            lastStreamPart("ddee"),
        )
    }

    @Test
    fun receiveStream_frameOfAnotherStream_fails(): TestResult {
        return assertStreamFails(
            streamPart("aa"),
            lastStreamPart(hex = "bb", payloadId = 3),
        )
    }

    @Test
    fun receiveStream_errorPacket_fails(): TestResult {
        return runTest {
            assertFailsWith<PhoneErrorException> {
                exchangeReceiving(streamPart("aa"), errorPacket, lastStreamPart("bb"))
                    .receiveStream(maxSizeBytes = MAX_SIZE_BYTES)
            }
        }
    }

    @Test
    fun receiveStream_streamError_fails(): TestResult {
        return assertStreamFails(
            streamPart("aa"),
            streamError,
            lastStreamPart("bb"),
        )
    }

    @Test
    fun receiveStream_phoneLeavesBeforeLastFrame_reportsIt(): TestResult {
        return runTest {
            assertFailsWith<PhoneDisconnectedException> {
                exchangeReceiving(streamPart("aa")).receiveStream(maxSizeBytes = MAX_SIZE_BYTES)
            }
        }
    }

    private fun assertStreamReceived(expected: String, vararg frames: Frame): TestResult {
        return runTest {
            val content = exchangeReceiving(*frames).receiveStream(maxSizeBytes = MAX_SIZE_BYTES)

            assertContentEquals(expected = hexBytes(expected), actual = content)
        }
    }

    private fun assertStreamFails(vararg frames: Frame): TestResult {
        return runTest {
            assertFailsWith<ProtocolException> {
                exchangeReceiving(*frames).receiveStream(maxSizeBytes = MAX_SIZE_BYTES)
            }
        }
    }

    private fun exchangeReceiving(vararg frames: Frame): MessageExchange {
        val incoming = frames.fold(initial = ByteArray(size = 0)) { bytes, frame ->
            bytes + frame.encode()
        }

        return MessageExchange(byteStream = FakePhoneByteStream(incoming = incoming))
    }

    private fun streamPart(hex: String): Frame {
        return streamFrame(hex = hex, payloadId = 2, isLast = false)
    }

    private fun lastStreamPart(hex: String, payloadId: Long = 2): Frame {
        return streamFrame(hex = hex, payloadId = payloadId, isLast = true)
    }

    private fun streamFrame(hex: String, payloadId: Long, isLast: Boolean): Frame {
        return Frame(
            type = FrameType.STREAM,
            payloadId = PayloadId(value = payloadId),
            isLast = isLast,
            payload = hexBytes(hex),
        )
    }
}
