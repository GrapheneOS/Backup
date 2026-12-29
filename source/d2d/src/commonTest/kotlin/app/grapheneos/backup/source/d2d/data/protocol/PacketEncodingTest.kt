package app.grapheneos.backup.source.d2d.data.protocol

import app.grapheneos.backup.source.d2d.data.protocol.model.IncomingPacket
import app.grapheneos.backup.source.d2d.data.protocol.model.OutgoingPacket
import app.grapheneos.backup.source.d2d.data.protocol.model.PhoneErrorException
import app.grapheneos.backup.source.d2d.data.protocol.model.ProtocolException
import app.grapheneos.backup.source.d2d.data.protocol.model.SessionId
import app.grapheneos.backup.source.d2d.testutil.hexBytes
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

private const val HANDSHAKE = "08011a3a 08da81ec96fdffffffff01 1001 1805" +
    " 2a083031323361626364 6025 a20106476f6f676c65 da01084d792070686f6e65" +
    " e20108506978656c203130"

// The encoded packets come from Google's own compiler: protoc --encode.
internal class PacketEncodingTest {
    @Test
    fun encode_handshake_matchesProtoc() {
        assertEncoded(
            expected = HANDSHAKE,
            packet = OutgoingPacket.Handshake(
                sessionId = SessionId(value = "0123abcd"),
                manufacturer = "Google",
                model = "Pixel 10",
                displayName = "My phone",
                sdkVersion = 37,
            ),
        )
    }

    @Test
    fun encode_authorizationRequest_matchesProtoc() {
        assertEncoded(expected = "0803", packet = OutgoingPacket.AuthorizationRequest)
    }

    @Test
    fun encode_supportedTypesRequest_hasEmptyFilter() {
        assertEncoded(expected = "0806 5a020a00", packet = OutgoingPacket.SupportedTypesRequest)
    }

    @Test
    fun encode_summaryRequest_matchesProtoc() {
        assertEncoded(expected = "0807", packet = OutgoingPacket.SummaryRequest)
    }

    @Test
    fun decodePacket_handshake_isAccepted() {
        assertEquals(expected = IncomingPacket.Handshake, actual = decode(HANDSHAKE))
    }

    @Test
    fun decodePacket_handshakeWithAnotherMagicNumber_fails() {
        assertInvalid("08011a04 08011001")
    }

    @Test
    fun decodePacket_handshakeWithAnotherMajorVersion_fails() {
        assertInvalid("08011a0d 08da81ec96fdffffffff01 1002")
    }

    @Test
    fun decodePacket_handshakeWithoutBody_fails() {
        assertInvalid("0801")
    }

    @Test
    fun decodePacket_authorizationGranted_isRead() {
        assertEquals(
            expected = IncomingPacket.AuthorizationGranted,
            actual = decode("0804 32110a0f616461406578616d706c652e636f6d"),
        )
    }

    @Test
    fun decodePacket_error_failsWithItsCode() {
        val error = assertFailsWith<PhoneErrorException> {
            decode("080d 2208 0805 120474657874")
        }

        assertEquals(expected = 5, actual = error.code)
    }

    @Test
    fun decodePacket_errorWithoutBody_failsWithCodeZero() {
        val error = assertFailsWith<PhoneErrorException> {
            decode("080d")
        }

        assertEquals(expected = 0, actual = error.code)
    }

    @Test
    fun decodePacket_unusedType_isOther() {
        assertEquals(expected = IncomingPacket.Other(type = 12), actual = decode("080c"))
    }

    @Test
    fun decodePacket_withoutType_fails() {
        assertInvalid("2208 0805 120474657874")
    }

    private fun assertEncoded(expected: String, packet: OutgoingPacket) {
        assertContentEquals(expected = hexBytes(expected), actual = packet.encode())
    }

    private fun assertInvalid(hex: String) {
        assertFailsWith<ProtocolException> {
            decode(hex)
        }
    }

    private fun decode(hex: String): IncomingPacket {
        return decodePacket(bytes = hexBytes(hex))
    }
}
