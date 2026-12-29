package app.grapheneos.backup.source.d2d.data.protocol

import app.grapheneos.backup.source.d2d.data.protocol.model.IncomingPacket
import app.grapheneos.backup.source.d2d.data.protocol.model.OutgoingPacket
import app.grapheneos.backup.source.d2d.data.protocol.model.PhoneErrorException
import app.grapheneos.backup.source.d2d.data.protocol.model.ProtobufField
import app.grapheneos.backup.source.d2d.data.protocol.model.ProtocolException

// Google Play services on the other phone runs the copy, and there is no public description of its
// packets. The numbers below are the ones that its version 26.45.31 uses.
private const val TYPE_HANDSHAKE = 1L
private const val TYPE_AUTHORIZATION_REQUEST = 3L
private const val TYPE_AUTHORIZATION_GRANTED = 4L
private const val TYPE_SUPPORTED_TYPES_REQUEST = 6L
private const val TYPE_SUMMARY_REQUEST = 7L
private const val TYPE_ERROR = 13L

private const val FIELD_TYPE = 1
private const val FIELD_HANDSHAKE = 3
private const val FIELD_ERROR = 4
private const val FIELD_SUPPORTED_TYPES_REQUEST = 11

private const val HANDSHAKE_FIELD_MAGIC = 1
private const val HANDSHAKE_FIELD_MAJOR_VERSION = 2
private const val HANDSHAKE_FIELD_MINOR_VERSION = 3
private const val HANDSHAKE_FIELD_SESSION_ID = 5
private const val HANDSHAKE_FIELD_SDK_VERSION = 12
private const val HANDSHAKE_FIELD_MANUFACTURER = 20
private const val HANDSHAKE_FIELD_DISPLAY_NAME = 27
private const val HANDSHAKE_FIELD_MODEL = 28

private const val ERROR_FIELD_CODE = 1

private const val SUPPORTED_TYPES_REQUEST_FIELD_FILTER = 1

// Both phones end the session when the other one sends another number or another major version.
private const val HANDSHAKE_MAGIC = -757_399_334L
private const val MAJOR_VERSION = 1L
private const val MINOR_VERSION = 5L

internal fun OutgoingPacket.encode(): ByteArray {
    return when (this) {
        is OutgoingPacket.Handshake -> {
            encodePacket(
                type = TYPE_HANDSHAKE,
                body = ProtobufField.Bytes(number = FIELD_HANDSHAKE, value = encodeBody()),
            )
        }

        OutgoingPacket.AuthorizationRequest -> encodePacket(type = TYPE_AUTHORIZATION_REQUEST)

        OutgoingPacket.SupportedTypesRequest -> {
            encodePacket(
                type = TYPE_SUPPORTED_TYPES_REQUEST,
                body = ProtobufField.Bytes(
                    number = FIELD_SUPPORTED_TYPES_REQUEST,
                    value = encodeEmptyFilter(),
                ),
            )
        }

        OutgoingPacket.SummaryRequest -> encodePacket(type = TYPE_SUMMARY_REQUEST)
    }
}

private fun encodePacket(type: Long, body: ProtobufField? = null): ByteArray {
    val typeField = ProtobufField.Integer(number = FIELD_TYPE, value = type)

    return encodeProtobufMessage(fields = listOfNotNull(typeField, body))
}

private fun OutgoingPacket.Handshake.encodeBody(): ByteArray {
    return encodeProtobufMessage(
        fields = listOf(
            ProtobufField.Integer(number = HANDSHAKE_FIELD_MAGIC, value = HANDSHAKE_MAGIC),
            ProtobufField.Integer(number = HANDSHAKE_FIELD_MAJOR_VERSION, value = MAJOR_VERSION),
            ProtobufField.Integer(number = HANDSHAKE_FIELD_MINOR_VERSION, value = MINOR_VERSION),
            textField(number = HANDSHAKE_FIELD_SESSION_ID, text = sessionId.value),
            ProtobufField.Integer(
                number = HANDSHAKE_FIELD_SDK_VERSION,
                value = sdkVersion.toLong(),
            ),
            textField(number = HANDSHAKE_FIELD_MANUFACTURER, text = manufacturer),
            textField(number = HANDSHAKE_FIELD_DISPLAY_NAME, text = displayName),
            textField(number = HANDSHAKE_FIELD_MODEL, text = model),
        ),
    )
}

private fun textField(number: Int, text: String): ProtobufField {
    return ProtobufField.Bytes(number = number, value = text.encodeToByteArray())
}

/** With an empty filter the other phone names every type of data that it can send. */
private fun encodeEmptyFilter(): ByteArray {
    return encodeProtobufMessage(
        fields = listOf(
            ProtobufField.Bytes(
                number = SUPPORTED_TYPES_REQUEST_FIELD_FILTER,
                value = ByteArray(size = 0),
            ),
        ),
    )
}

/**
 * @throws PhoneErrorException when the packet reports an error.
 * @throws ProtocolException when the bytes aren't a packet of the supported version.
 */
internal fun decodePacket(bytes: ByteArray): IncomingPacket {
    val packet = ProtobufMessage(encoded = bytes)

    val type = packet.integer(number = FIELD_TYPE)
        ?: throw ProtocolException(message = "A packet has no type")

    return when (type) {
        TYPE_HANDSHAKE -> {
            checkHandshake(handshake = packet.message(number = FIELD_HANDSHAKE))
            IncomingPacket.Handshake
        }

        TYPE_AUTHORIZATION_GRANTED -> IncomingPacket.AuthorizationGranted

        TYPE_ERROR -> {
            val error = packet.message(number = FIELD_ERROR)

            throw PhoneErrorException(code = error?.integer(number = ERROR_FIELD_CODE) ?: 0)
        }

        else -> IncomingPacket.Other(type = type)
    }
}

private fun checkHandshake(handshake: ProtobufMessage?) {
    val majorVersion = handshake?.integer(number = HANDSHAKE_FIELD_MAJOR_VERSION)

    if (handshake?.integer(number = HANDSHAKE_FIELD_MAGIC) != HANDSHAKE_MAGIC) {
        throw ProtocolException(message = "The handshake has another magic number")
    }

    if (majorVersion != MAJOR_VERSION) {
        throw ProtocolException(message = "Unsupported protocol version $majorVersion")
    }
}
