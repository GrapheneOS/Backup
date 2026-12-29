package app.grapheneos.backup.ui.choose.folders.screen.model

import androidx.compose.runtime.Immutable
import app.grapheneos.backup.source.d2d.data.model.FolderPath

/** @property path Null for the files that lie outside any folder. */
@Immutable
internal data class FolderUiModel(
    val path: FolderPath?,
    val hasRepeatedName: Boolean,
    val itemCount: Int,
    val sizeBytes: Long,
    val checked: Boolean,
)
