package app.grapheneos.backup.source.d2d.data.model

/** @property path Relative to the storage root, such as "DCIM/Camera", or null for the root. */
public data class Folder(
    val path: String?,
    val itemCount: Int,
    val sizeBytes: Long,
)
