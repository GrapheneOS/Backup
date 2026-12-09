package app.grapheneos.backup.source.d2d.data.model

/** @property path Null for the storage root itself. */
public data class Folder(
    val path: FolderPath?,
    val itemCount: Int,
    val sizeBytes: Long,
)
