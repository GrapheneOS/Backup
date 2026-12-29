package app.grapheneos.backup.ui.choose.folders

import app.grapheneos.backup.source.d2d.data.model.FolderPath
import app.grapheneos.backup.ui.choose.folders.screen.model.FolderUiModel

internal val cameraFolder = FolderUiModel(
    path = FolderPath(value = "DCIM/Camera"),
    hasRepeatedName = false,
    itemCount = 6_120,
    sizeBytes = 19_200_000_000,
    checked = true,
)

internal val moviesFolder = FolderUiModel(
    path = FolderPath(value = "Movies"),
    hasRepeatedName = false,
    itemCount = 14,
    sizeBytes = 700_000_000,
    checked = false,
)

internal val filesOutsideFolders = FolderUiModel(
    path = null,
    hasRepeatedName = false,
    itemCount = 12,
    sizeBytes = 12_000_000,
    checked = true,
)
