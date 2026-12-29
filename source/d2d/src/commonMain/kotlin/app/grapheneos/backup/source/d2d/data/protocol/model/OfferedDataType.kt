package app.grapheneos.backup.source.d2d.data.protocol.model

/** The types of data that this app copies. The other phone may offer more, such as wallet passes. */
internal enum class OfferedDataType(
    val wireValue: Long,
) {
    CONTACTS(wireValue = 1),
    PHOTOS(wireValue = 2),
    DOWNLOADS(wireValue = 3),
    DOCUMENTS(wireValue = 4),
    MUSIC(wireValue = 5),
    APP_DATA(wireValue = 6),
    APKS(wireValue = 7),
    MESSAGE_ATTACHMENTS(wireValue = 8),
    VIDEOS(wireValue = 10),
}
