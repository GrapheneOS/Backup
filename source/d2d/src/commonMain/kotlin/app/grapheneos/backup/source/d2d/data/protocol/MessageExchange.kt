package app.grapheneos.backup.source.d2d.data.protocol

import app.grapheneos.backup.source.d2d.data.model.PhoneDisconnectedException
import app.grapheneos.backup.source.d2d.data.protocol.model.Frame
import app.grapheneos.backup.source.d2d.data.protocol.model.FrameType
import app.grapheneos.backup.source.d2d.data.protocol.model.IncomingPacket
import app.grapheneos.backup.source.d2d.data.protocol.model.OutgoingPacket
import app.grapheneos.backup.source.d2d.data.protocol.model.PayloadId
import app.grapheneos.backup.source.d2d.data.protocol.model.PhoneErrorException
import app.grapheneos.backup.source.d2d.data.protocol.model.ProtocolException

/**
 * Sends and receives whole control packets and streams, which frames carry over the cable. One call
 * at a time: the frames of two streams must not mix. After a failure or a cancelled call the next
 * bytes can belong to anything, so the session has to end.
 */
internal class MessageExchange(
    private val byteStream: PhoneByteStream,
) {
    private var lastPayloadId = 0L

    /** @throws PhoneDisconnectedException when the phone leaves the cable. */
    suspend fun sendPacket(packet: OutgoingPacket) {
        sendFrame(type = FrameType.CONTROL_PACKET, payload = packet.encode())
    }

    /**
     * Sends the stream in one frame, so [content] can have up to 10 MiB.
     *
     * @throws PhoneDisconnectedException when the phone leaves the cable.
     * @throws IllegalArgumentException when [content] is larger.
     */
    suspend fun sendStream(content: ByteArray) {
        sendFrame(type = FrameType.STREAM, payload = content)
    }

    /**
     * Waits without a time limit.
     *
     * @throws PhoneDisconnectedException when the phone leaves the cable.
     * @throws PhoneErrorException when the packet reports an error.
     * @throws ProtocolException when a stream comes instead or the packet isn't valid.
     */
    suspend fun receivePacket(): IncomingPacket {
        val frame = byteStream.readFrame()

        if (frame.type != FrameType.CONTROL_PACKET) {
            throw ProtocolException(message = "The other phone sent a stream instead of a packet")
        }

        return decodePacket(bytes = frame.payload)
    }

    /**
     * Waits without a time limit and skips the packets that come in between.
     *
     * @throws PhoneDisconnectedException when the phone leaves the cable.
     * @throws PhoneErrorException when one of those packets reports an error.
     * @throws ProtocolException when the stream or one of those packets isn't valid, or when the
     *   stream has more than [maxSizeBytes] or ends because the other phone couldn't read its data.
     */
    suspend fun receiveStream(maxSizeBytes: Int): ByteArray {
        val content = StreamContent(maxSizeBytes = maxSizeBytes)

        do {
            val frame = byteStream.readFrame()

            when (frame.type) {
                FrameType.CONTROL_PACKET -> decodePacket(bytes = frame.payload)

                FrameType.STREAM -> content.add(frame = frame)

                FrameType.STREAM_ERROR -> {
                    throw ProtocolException(message = "The other phone couldn't read its data")
                }
            }
        } while (frame.type != FrameType.STREAM || !frame.isLast)

        return content.toByteArray()
    }

    private suspend fun sendFrame(type: FrameType, payload: ByteArray) {
        lastPayloadId++

        val frame = Frame(
            type = type,
            payloadId = PayloadId(value = lastPayloadId),
            isLast = true,
            payload = payload,
        )

        byteStream.write(bytes = frame.encode())
    }
}

private class StreamContent(
    private val maxSizeBytes: Int,
) {
    private var payloadId: PayloadId? = null

    // Larger than the content, so that not every frame has to copy what came before it.
    private var buffer = ByteArray(size = 0)
    private var sizeBytes = 0

    fun add(frame: Frame) {
        val expectedPayloadId = payloadId ?: frame.payloadId

        if (frame.payloadId != expectedPayloadId) {
            throw ProtocolException(message = "The other phone mixed two streams")
        }

        if (frame.payload.size > maxSizeBytes - sizeBytes) {
            throw ProtocolException(message = "A stream has more than $maxSizeBytes bytes")
        }

        payloadId = expectedPayloadId
        append(bytes = frame.payload)
    }

    fun toByteArray(): ByteArray {
        return buffer.copyOf(newSize = sizeBytes)
    }

    private fun append(bytes: ByteArray) {
        val newSizeBytes = sizeBytes + bytes.size

        if (newSizeBytes > buffer.size) {
            buffer = buffer.copyOf(newSize = maxOf(a = newSizeBytes, b = 2 * buffer.size))
        }

        bytes.copyInto(destination = buffer, destinationOffset = sizeBytes)
        sizeBytes = newSizeBytes
    }
}
