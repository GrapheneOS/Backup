package app.grapheneos.backup.source.d2d.data.protocol

import app.grapheneos.backup.source.d2d.data.protocol.model.ProtobufField
import app.grapheneos.backup.source.d2d.data.protocol.model.ProtocolException
import app.grapheneos.backup.source.d2d.testutil.hexBytes
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

internal class ProtobufMessageTest {
    @Test
    fun encodeProtobufMessage_everyKindOfField_matchesProtoc() {
        val encoded = encodeProtobufMessage(
            fields = listOf(
                ProtobufField.Integer(number = 1, value = 150),
                ProtobufField.Integer(number = 2, value = -1),
                ProtobufField.Bytes(number = 3, value = "text".encodeToByteArray()),
                ProtobufField.Integer(number = 536_870_911, value = 1),
            ),
        )

        // Google's own compiler made these bytes: protoc --encode.
        assertContentEquals(
            expected = hexBytes("089601 10ffffffffffffffffff01 1a0474657874 f8ffffff0f01"),
            actual = encoded,
        )
    }

    @Test
    fun integer_severalBytes_isRead() {
        assertEquals(expected = 150, actual = message("089601").integer(number = 1))
    }

    @Test
    fun integer_negative_isRead() {
        val message = message("10ffffffffffffffffff01")

        assertEquals(expected = -1, actual = message.integer(number = 2))
    }

    @Test
    fun integer_afterNumbersOfFixedSize_isRead() {
        val message = message("2507000000 290900000000000000 f8ffffff0f01")

        assertEquals(expected = 1, actual = message.integer(number = 536_870_911))
    }

    @Test
    fun integer_repeatedField_isTheLastValue() {
        assertEquals(expected = 2, actual = message("0801 0802").integer(number = 1))
    }

    @Test
    fun integer_missingField_isNull() {
        assertNull(message("0801").integer(number = 2))
    }

    @Test
    fun integer_fieldWithText_isNull() {
        assertNull(message("0a0474657874").integer(number = 1))
    }

    @Test
    fun text_repeatedField_isTheLastValue() {
        assertEquals(expected = "b", actual = message("0a0161 0a0162").text(number = 1))
    }

    @Test
    fun messages_repeatedField_keepTheirOrder() {
        val messages = message("0a020801 1001 0a020802").messages(number = 1)

        assertEquals(
            expected = listOf<Long?>(1, 2),
            actual = messages.map { nested -> nested.integer(number = 1) }.toList(),
        )
    }

    @Test
    fun integer_messageEndsInsideKey_fails() {
        assertInvalid("0801 88")
    }

    @Test
    fun integer_messageEndsBeforeValue_fails() {
        assertInvalid("0801 08")
    }

    @Test
    fun integer_bytesLongerThanMessage_fails() {
        assertInvalid("0801 12026e")
    }

    @Test
    fun integer_bytesWithNegativeSize_fails() {
        assertInvalid("0801 12ffffffffffffffffff01")
    }

    @Test
    fun integer_messageEndsInsideNumberOfFixedSize_fails() {
        assertInvalid("0801 25070000")
    }

    @Test
    fun integer_moreThanTenBytes_fails() {
        assertInvalid("0801 10ffffffffffffffffffff01")
    }

    @Test
    fun integer_fieldNumberZero_fails() {
        assertInvalid("0801 0001")
    }

    @Test
    fun integer_fieldNumberAboveMaximum_fails() {
        assertInvalid("0801 808080801001")
    }

    @Test
    fun integer_unknownWireType_fails() {
        assertInvalid("0801 0b")
    }

    private fun assertInvalid(hex: String) {
        assertFailsWith<ProtocolException> {
            message(hex).integer(number = 1)
        }
    }

    private fun message(hex: String): ProtobufMessage {
        return ProtobufMessage(encoded = hexBytes(hex))
    }
}
