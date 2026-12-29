package app.grapheneos.backup.ui.choose.data.model

import app.grapheneos.backup.source.d2d.data.model.DataCategory

internal enum class FolderCategory(
    val dataCategory: DataCategory,
) {
    PHOTOS(dataCategory = DataCategory.PHOTOS),
    FILES(dataCategory = DataCategory.FILES),
}
