package app.grapheneos.backup.source.d2d.data.protocol.model

/** A control packet that the other phone sends. */
internal sealed interface IncomingPacket {
    /** The other phone speaks a version of the protocol that this app knows. */
    data object Handshake : IncomingPacket

    /** The user of the other phone agreed to copy the data. */
    data object AuthorizationGranted : IncomingPacket

    /** A packet that this app has no use for, such as a health report. */
    data class Other(
        val type: Long,
    ) : IncomingPacket
}
