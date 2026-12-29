package app.grapheneos.backup.source.d2d.data.protocol

import app.grapheneos.backup.source.d2d.data.model.PhoneDisconnectedException
import app.grapheneos.backup.source.d2d.data.protocol.model.Frame
import app.grapheneos.backup.source.d2d.data.protocol.model.FrameType
import app.grapheneos.backup.source.d2d.data.protocol.model.PayloadId
import app.grapheneos.backup.source.d2d.data.protocol.model.ProtobufField
import app.grapheneos.backup.source.d2d.data.protocol.model.ProtocolException

// There is no public description of the frames. Google Play services runs the copy on the other
// phone, and these are the limits and field numbers of its version 26.45.31. It ends the session
// when a header or a payload is larger.
private const val MAX_HEADER_SIZE_BYTES = 1024L
private const val MAX_PAYLOAD_SIZE_BYTES = 10L * 1024 * 1024

private const val FIELD_TYPE = 1
private const val FIELD_PAYLOAD_SIZE = 2
private const val FIELD_IS_LAST = 3
private const val FIELD_PAYLOAD_ID = 4

private const val BYTE_MASK = 0xFFL

/** A frame is the size of its header in four bytes, then the header and the payload. */
internal fun Frame.encode(): ByteArray {
    require(payload.size <= MAX_PAYLOAD_SIZE_BYTES) {
        "The other phone doesn't accept a frame of this size"
    }

    val isLastValue = when {
        isLast -> 1L
        else -> 0L
    }

    val header = encodeProtobufMessage(
        fields = listOf(
            ProtobufField.Integer(number = FIELD_TYPE, value = type.wireValue),
            ProtobufField.Integer(number = FIELD_PAYLOAD_SIZE, value = payload.size.toLong()),
            ProtobufField.Integer(number = FIELD_IS_LAST, value = isLastValue),
            ProtobufField.Integer(number = FIELD_PAYLOAD_ID, value = payloadId.value),
        ),
    )

    return encodeSize(size = header.size) + header + payload
}

/**
 * @throws PhoneDisconnectedException when the phone leaves the cable.
 * @throws ProtocolException when the bytes aren't a frame.
 */
internal suspend fun PhoneByteStream.readFrame(): Frame {
    val headerSize = decodeSize(bytes = read(size = Int.SIZE_BYTES))

    if (headerSize > MAX_HEADER_SIZE_BYTES) {
        throw ProtocolException(message = "A frame header of $headerSize bytes is too long")
    }

    val header = ProtobufMessage(encoded = read(size = headerSize.toInt()))
    val payloadSize = header.integer(number = FIELD_PAYLOAD_SIZE) ?: 0
    val isLastValue = header.integer(number = FIELD_IS_LAST) ?: 0

    if (payloadSize !in 0..MAX_PAYLOAD_SIZE_BYTES) {
        throw ProtocolException(message = "A frame can't have $payloadSize bytes of payload")
    }

    return Frame(
        type = decodeFrameType(wireValue = header.integer(number = FIELD_TYPE)),
        payloadId = PayloadId(value = header.integer(number = FIELD_PAYLOAD_ID) ?: 0),
        isLast = isLastValue != 0L,
        payload = read(size = payloadSize.toInt()),
    )
}

private fun decodeFrameType(wireValue: Long?): FrameType {
    return FrameType.entries.find { type -> type.wireValue == wireValue }
        ?: throw ProtocolException(message = "Unknown frame type $wireValue")
}

private fun encodeSize(size: Int): ByteArray {
    return ByteArray(size = Int.SIZE_BYTES) { index ->
        val shift = Byte.SIZE_BITS * (Int.SIZE_BYTES - 1 - index)

        (size shr shift).toByte()
    }
}

/** The four bytes are an unsigned number, so it may not fit an [Int]. */
private fun decodeSize(bytes: ByteArray): Long {
    return bytes.fold(initial = 0L) { size, byte ->
        (size shl Byte.SIZE_BITS) or (byte.toLong() and BYTE_MASK)
    }
}
