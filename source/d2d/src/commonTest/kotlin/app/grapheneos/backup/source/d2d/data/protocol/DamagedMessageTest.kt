package app.grapheneos.backup.source.d2d.data.protocol

import app.grapheneos.backup.source.d2d.data.model.PhoneDisconnectedException
import app.grapheneos.backup.source.d2d.data.protocol.model.IncomingPacket
import app.grapheneos.backup.source.d2d.data.protocol.model.PhoneErrorException
import app.grapheneos.backup.source.d2d.data.protocol.model.ProtocolException
import app.grapheneos.backup.source.d2d.testutil.FakePhoneByteStream
import app.grapheneos.backup.source.d2d.testutil.hexBytes
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.runTest

private const val ATTEMPTS = 5_000

/**
 * Changes valid messages at random. Each must still be read or be reported as invalid, and any other
 * exception fails the test. The seed is fixed, so a failure can be repeated.
 */
internal class DamagedMessageTest {
    private val random = Random(seed = 1)

    @Test
    fun decodePacket_damaged_isReadOrReported() {
        val handshake = hexBytes("08011a0d 08da81ec96fdffffffff01 1001")

        assertEquals(expected = IncomingPacket.Handshake, actual = decodePacket(bytes = handshake))

        repeat(times = ATTEMPTS) {
            try {
                decodePacket(bytes = damage(bytes = handshake))
            } catch (_: ProtocolException) {
                // The damage was found.
            } catch (_: PhoneErrorException) {
                // The damage turned the handshake into an error.
            }
        }
    }

    @Test
    fun decodeSummary_damaged_isReadOrReported() {
        val summary = hexBytes("0a16 0a021002 2205 0a01611001 2209 0a01621080bcc1960b")

        assertEquals(expected = 2, actual = decodeSummary(bytes = summary).single().items.size)

        repeat(times = ATTEMPTS) {
            try {
                decodeSummary(bytes = damage(bytes = summary))
            } catch (_: ProtocolException) {
                // The damage was found.
            }
        }
    }

    @Test
    fun readFrame_damaged_isReadOrReported(): TestResult {
        val encoded = hexBytes("00000008 0802100318002007 aabbcc")

        return runTest {
            val frame = FakePhoneByteStream(incoming = encoded).readFrame()

            assertContentEquals(expected = hexBytes("aabbcc"), actual = frame.payload)

            repeat(times = ATTEMPTS) {
                try {
                    FakePhoneByteStream(incoming = damage(bytes = encoded)).readFrame()
                } catch (_: ProtocolException) {
                    // The damage was found.
                } catch (_: PhoneDisconnectedException) {
                    // The bytes end before the frame does.
                }
            }
        }
    }

    /** Replaces up to three bytes and sometimes cuts off the end. */
    private fun damage(bytes: ByteArray): ByteArray {
        val damaged = bytes.copyOf()

        repeat(times = random.nextInt(from = 1, until = 4)) {
            damaged[random.nextInt(until = damaged.size)] = random.nextInt().toByte()
        }

        return when {
            random.nextBoolean() -> damaged
            else -> damaged.copyOf(newSize = random.nextInt(until = damaged.size))
        }
    }
}
