package app.grapheneos.backup.source.d2d.data.protocol

import app.grapheneos.backup.source.d2d.data.model.PhoneDisconnectedException

/** The bytes that go over the cable in both directions. */
internal interface PhoneByteStream {
    /**
     * Suspends until the other phone has sent [size] bytes. Returns at once when it is 0.
     *
     * @throws PhoneDisconnectedException when the phone leaves the cable.
     */
    suspend fun read(size: Int): ByteArray

    /** @throws PhoneDisconnectedException when the phone leaves the cable. */
    suspend fun write(bytes: ByteArray)
}
