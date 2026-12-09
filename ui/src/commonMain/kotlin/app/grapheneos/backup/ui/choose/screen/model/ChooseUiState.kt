package app.grapheneos.backup.ui.choose.screen.model

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList

@Immutable
internal sealed interface ChooseUiState {
    /** @property connected False only while Connect replaces this screen. */
    @Immutable
    data class Choosing(
        val categories: ImmutableList<CategoryUiModel>,
        val storage: StorageUiModel,
        val connected: Boolean,
    ) : ChooseUiState {
        val canStartTransfer: Boolean
            get() {
                return connected && categories.any(CategoryUiModel::checked)
            }
    }

    /** @property freeBytes Kept for the storage card, which comes back when the user tries again. */
    @Immutable
    data class InventoryFailed(
        val freeBytes: Long?,
    ) : ChooseUiState
}
