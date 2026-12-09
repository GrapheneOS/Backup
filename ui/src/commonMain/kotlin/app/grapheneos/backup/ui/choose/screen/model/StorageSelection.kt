package app.grapheneos.backup.ui.choose.screen.model

import androidx.compose.runtime.Immutable

@Immutable
internal sealed interface StorageSelection {
    @Immutable
    data object Empty : StorageSelection

    @Immutable
    data object Counting : StorageSelection

    @Immutable
    data class Selected(
        val bytes: Long,
        val freeSpaceFraction: Float?,
    ) : StorageSelection
}
