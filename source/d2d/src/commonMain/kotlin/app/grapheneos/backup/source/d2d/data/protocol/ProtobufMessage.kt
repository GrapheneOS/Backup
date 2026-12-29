package app.grapheneos.backup.source.d2d.data.protocol

import app.grapheneos.backup.source.d2d.data.protocol.model.ProtobufField
import app.grapheneos.backup.source.d2d.data.protocol.model.ProtocolException

/**
 * A message in the format of https://protobuf.dev/programming-guides/encoding/.
 *
 * Every function that reads a field goes through [encoded] again and throws a [ProtocolException]
 * when it isn't a valid message. [messages] does so only when its sequence is read, which works
 * once. No list of the fields is kept: the other phone could fill the memory with millions of tiny
 * ones.
 */
internal class ProtobufMessage(
    private val encoded: ByteArray,
) {
    // When a number or a text repeats, protobuf takes the last value.
    fun integer(number: Int): Long? {
        return fields()
            .filterIsInstance<ProtobufField.Integer>()
            .lastOrNull { field -> field.number == number }
            ?.value
    }

    fun text(number: Int): String? {
        return bytes(number = number).lastOrNull()?.decodeToString()
    }

    // Protobuf would merge a repeated message, but no known sender splits one.
    fun message(number: Int): ProtobufMessage? {
        return messages(number = number).lastOrNull()
    }

    fun messages(number: Int): Sequence<ProtobufMessage> {
        return bytes(number = number).map { bytes -> ProtobufMessage(encoded = bytes) }
    }

    private fun bytes(number: Int): Sequence<ByteArray> {
        return fields()
            .filterIsInstance<ProtobufField.Bytes>()
            .filter { field -> field.number == number }
            .map(ProtobufField.Bytes::value)
    }

    private fun fields(): Sequence<ProtobufField> {
        val reader = ProtobufReader(bytes = encoded)

        return generateSequence(reader::nextField)
    }
}

// Each field starts with a key: its number, and in the last three bits how its value is encoded.
private const val WIRE_TYPE_BITS = 3
private const val WIRE_TYPE_MASK = 0b111L
private const val MAX_FIELD_NUMBER = 536_870_911L

private const val WIRE_TYPE_VARINT = 0
private const val WIRE_TYPE_FIXED_64 = 1
private const val WIRE_TYPE_BYTES = 2
private const val WIRE_TYPE_FIXED_32 = 5

// A varint is a number in as few bytes as it needs. Each byte holds seven bits, the lowest first,
// and its highest bit says that another byte follows.
private const val VARINT_BITS = 7
private const val VARINT_MASK = 0x7F
private const val VARINT_MORE_BIT = 0x80

private class ProtobufReader(
    private val bytes: ByteArray,
) {
    private var position = 0

    fun nextField(): ProtobufField? {
        var field: ProtobufField? = null

        while (field == null && position < bytes.size) {
            field = readField()
        }

        return field
    }

    /** Returns null for a number of a fixed size, because this app needs none of those. */
    private fun readField(): ProtobufField? {
        val key = readVarint()
        val number = key ushr WIRE_TYPE_BITS

        if (number !in 1..MAX_FIELD_NUMBER) {
            throw ProtocolException(message = "Invalid protobuf field number")
        }

        return when (val wireType = (key and WIRE_TYPE_MASK).toInt()) {
            WIRE_TYPE_VARINT -> {
                ProtobufField.Integer(number = number.toInt(), value = readVarint())
            }

            WIRE_TYPE_BYTES -> {
                ProtobufField.Bytes(number = number.toInt(), value = readBytes(size = readVarint()))
            }

            WIRE_TYPE_FIXED_64 -> {
                skip(size = Long.SIZE_BYTES)
                null
            }

            WIRE_TYPE_FIXED_32 -> {
                skip(size = Int.SIZE_BYTES)
                null
            }

            else -> throw ProtocolException(message = "Unknown protobuf wire type $wireType")
        }
    }

    private fun readVarint(): Long {
        var value = 0L

        for (shift in 0 until Long.SIZE_BITS step VARINT_BITS) {
            val byte = readByte().toInt()

            value = value or ((byte and VARINT_MASK).toLong() shl shift)

            if (byte and VARINT_MORE_BIT == 0) {
                return value
            }
        }

        throw ProtocolException(message = "A protobuf number is too long")
    }

    private fun readByte(): Byte {
        if (position == bytes.size) {
            throw ProtocolException(message = "A protobuf message ends inside a number")
        }

        return bytes[position++]
    }

    private fun skip(size: Int) {
        readBytes(size = size.toLong())
    }

    private fun readBytes(size: Long): ByteArray {
        val start = position

        if (size !in 0..bytes.size - start) {
            throw ProtocolException(message = "A protobuf message ends inside a field")
        }

        position += size.toInt()
        return bytes.copyOfRange(fromIndex = start, toIndex = position)
    }
}

internal fun encodeProtobufMessage(fields: List<ProtobufField>): ByteArray {
    return fields.fold(initial = ByteArray(size = 0)) { encoded, field ->
        encoded + encode(field = field)
    }
}

private fun encode(field: ProtobufField): ByteArray {
    return when (field) {
        is ProtobufField.Integer -> {
            encodeKey(number = field.number, wireType = WIRE_TYPE_VARINT) +
                encodeVarint(value = field.value)
        }

        is ProtobufField.Bytes -> {
            encodeKey(number = field.number, wireType = WIRE_TYPE_BYTES) +
                encodeVarint(value = field.value.size.toLong()) +
                field.value
        }
    }
}

private fun encodeKey(number: Int, wireType: Int): ByteArray {
    return encodeVarint(value = (number.toLong() shl WIRE_TYPE_BITS) or wireType.toLong())
}

private fun encodeVarint(value: Long): ByteArray {
    val bytes = mutableListOf<Byte>()
    var rest = value

    while (rest ushr VARINT_BITS != 0L) {
        bytes += (rest.toInt() or VARINT_MORE_BIT).toByte()
        rest = rest ushr VARINT_BITS
    }

    bytes += rest.toByte()

    return bytes.toByteArray()
}
