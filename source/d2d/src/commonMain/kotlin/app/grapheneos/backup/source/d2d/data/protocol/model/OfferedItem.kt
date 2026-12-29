package app.grapheneos.backup.source.d2d.data.protocol.model

/**
 * @property name For a file its full path, such as "/storage/emulated/0/DCIM/Camera/1.jpg", for the
 *   data of an app its package name. Contacts and message attachments have a name without a path.
 *   App data can also hold two items that aren't apps: "restore_token_file" and "@pm@".
 *   It comes from the other phone, so a path may lead anywhere.
 * @property sizeBytes An estimate: the data of an app can be many times larger, and contacts count
 *   4096 bytes each, but nothing for those in a Google account or in one of many other apps.
 */
internal data class OfferedItem(
    val name: String,
    val sizeBytes: Long,
)
