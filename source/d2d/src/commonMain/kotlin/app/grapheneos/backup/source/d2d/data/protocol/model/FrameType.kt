package app.grapheneos.backup.source.d2d.data.protocol.model

internal enum class FrameType(
    val wireValue: Long,
) {
    CONTROL_PACKET(wireValue = 1),
    STREAM(wireValue = 2),

    /** Ends a stream whose data the sender couldn't read. */
    STREAM_ERROR(wireValue = 3),
}
