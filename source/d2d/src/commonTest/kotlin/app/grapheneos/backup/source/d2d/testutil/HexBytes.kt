package app.grapheneos.backup.source.d2d.testutil

/** Spaces may separate the parts of a message. */
internal fun hexBytes(hex: String): ByteArray {
    return hex.filterNot(Char::isWhitespace).hexToByteArray()
}
