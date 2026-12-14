package app.grapheneos.backup.ui.connect.screen.model

import androidx.compose.runtime.Immutable
import app.grapheneos.backup.source.d2d.data.model.SourcePhone
import kotlinx.collections.immutable.ImmutableList

@Immutable
internal sealed interface ConnectUiState {
    @Immutable
    data object Searching : ConnectUiState

    @Immutable
    data object NotFound : ConnectUiState

    @Immutable
    data class Choose(
        val phones: ImmutableList<SourcePhone>,
        val selected: SourcePhone,
    ) : ConnectUiState

    @Immutable
    data class Permission(
        val phone: SourcePhone,
        val next: TransferStage,
    ) : ConnectUiState

    @Immutable
    data class Declined(
        val request: Permission,
    ) : ConnectUiState

    @Immutable
    data class Confirm(
        val phone: SourcePhone,
    ) : ConnectUiState

    @Immutable
    data class Reading(
        val phone: SourcePhone,
    ) : ConnectUiState

    @Immutable
    data class AccessAgain(
        val request: Permission,
    ) : ConnectUiState
}
