package app.grapheneos.backup.source.d2d.data.model

public data class AppInventory(
    val packageName: PackageName,
    val sizeBytes: Long,
    val hasData: Boolean,
)
