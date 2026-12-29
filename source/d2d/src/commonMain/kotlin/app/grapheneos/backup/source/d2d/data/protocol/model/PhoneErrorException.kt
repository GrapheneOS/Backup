package app.grapheneos.backup.source.d2d.data.protocol.model

/**
 * The other phone reported that it can't go on.
 *
 * @property code There is no public list. In the code of Google Play services 5 stands for another
 *   magic number in the handshake and 6 for another major version of the protocol.
 */
internal class PhoneErrorException(
    val code: Long,
) : Exception("The other phone reported error $code")
