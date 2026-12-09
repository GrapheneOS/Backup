package app.grapheneos.backup.ui.choose.screen.model

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList

@Immutable
internal sealed interface ChooseUiState {
    val categories: ImmutableList<CategoryUiModel>
    val storage: StorageUiModel

    @Immutable
    data class Choosing(
        override val categories: ImmutableList<CategoryUiModel>,
        override val storage: StorageUiModel,
        val canStart: Boolean,
    ) : ChooseUiState

    // Shown while Connect replaces this screen: the same content, with Start transfer disabled.
    @Immutable
    data class Disconnected(
        override val categories: ImmutableList<CategoryUiModel>,
        override val storage: StorageUiModel,
    ) : ChooseUiState
}

internal fun ChooseUiState.canStart(): Boolean {
    return when (this) {
        is ChooseUiState.Choosing -> canStart
        is ChooseUiState.Disconnected -> false
    }
}
