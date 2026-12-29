package app.grapheneos.backup.source.d2d.testutil

import app.grapheneos.backup.source.d2d.data.model.PhoneDisconnectedException
import app.grapheneos.backup.source.d2d.data.protocol.PhoneByteStream

/** The other phone sends [incoming] and then leaves the cable. */
internal class FakePhoneByteStream(
    private val incoming: ByteArray = ByteArray(size = 0),
) : PhoneByteStream {
    var written: ByteArray = ByteArray(size = 0)
        private set

    private var position = 0

    override suspend fun read(size: Int): ByteArray {
        if (size > incoming.size - position) {
            throw PhoneDisconnectedException()
        }

        position += size
        return incoming.copyOfRange(fromIndex = position - size, toIndex = position)
    }

    override suspend fun write(bytes: ByteArray) {
        written += bytes
    }
}
