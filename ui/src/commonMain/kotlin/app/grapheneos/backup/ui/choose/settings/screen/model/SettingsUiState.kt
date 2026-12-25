package app.grapheneos.backup.ui.choose.settings.screen.model

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList

@Immutable
internal sealed interface SettingsUiState {
    @Immutable
    data object Counting : SettingsUiState

    @Immutable
    data object NothingSupported : SettingsUiState

    @Immutable
    data class Counted(
        val groups: ImmutableList<SettingsGroupUiModel>,
    ) : SettingsUiState
}
