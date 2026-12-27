package app.grapheneos.backup.ui.choose.folders.screen.model

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList

@Immutable
internal sealed interface FoldersUiState {
    @Immutable
    data object Counting : FoldersUiState

    @Immutable
    data object NoFolders : FoldersUiState

    @Immutable
    data class Counted(
        val folders: ImmutableList<FolderUiModel>,
    ) : FoldersUiState {
        val selectedCount: Int
            get() {
                return folders.count(FolderUiModel::checked)
            }

        val totalBytes: Long
            get() {
                return folders.sumOf(FolderUiModel::sizeBytes)
            }

        val selectedBytes: Long
            get() {
                return folders.filter(FolderUiModel::checked).sumOf(FolderUiModel::sizeBytes)
            }
    }
}
