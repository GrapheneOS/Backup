package app.grapheneos.backup.source.d2d.data.protocol.model

/**
 * The other phone broke the protocol, sent more than this app accepts or couldn't read its data.
 *
 * @param message Goes to the log, so it may hold numbers that the phone sent, but never a text.
 */
internal class ProtocolException(
    message: String,
) : Exception(message)
