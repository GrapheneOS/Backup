package app.grapheneos.backup.source.d2d.data.protocol.model

internal sealed interface ProtobufField {
    /** Stands for the name of the field, which isn't sent. */
    val number: Int

    /** A whole number, an enum entry or a boolean, which is 0 or 1. */
    class Integer(
        override val number: Int,
        val value: Long,
    ) : ProtobufField

    /** A text, plain bytes or a nested message. */
    class Bytes(
        override val number: Int,
        val value: ByteArray,
    ) : ProtobufField
}
