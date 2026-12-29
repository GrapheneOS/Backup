package app.grapheneos.backup.source.d2d.data.protocol.model

/**
 * What both phones send over the cable, one after another. A control packet takes one frame, and a
 * stream takes as many as it needs.
 *
 * @property isLast Whether the packet or the stream ends with this frame.
 */
internal class Frame(
    val type: FrameType,
    val payloadId: PayloadId,
    val isLast: Boolean,
    val payload: ByteArray,
)
