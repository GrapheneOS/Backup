package app.grapheneos.backup.source.d2d.data.protocol.model

/** A control packet that this phone sends. */
internal sealed interface OutgoingPacket {
    /**
     * Has to come first.
     *
     * @property displayName How the other phone names this one to the user.
     */
    data class Handshake(
        val sessionId: SessionId,
        val manufacturer: String,
        val model: String,
        val displayName: String,
        val sdkVersion: Int,
    ) : OutgoingPacket

    /** Makes the other phone ask its user whether to copy the data. */
    data object AuthorizationRequest : OutgoingPacket

    /** Asks which types of data the other phone can send. It answers with a stream. */
    data object SupportedTypesRequest : OutgoingPacket

    /**
     * Asks what the other phone has of each type. A stream with the types has to follow: the other
     * phone's answer to [SupportedTypesRequest] as it came. It answers with a stream again.
     */
    data object SummaryRequest : OutgoingPacket
}
