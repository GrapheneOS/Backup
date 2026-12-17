package app.grapheneos.backup.ui.choose.screen.model

import androidx.compose.runtime.Immutable

@Immutable
internal data class StorageUiModel(
    val selection: StorageSelection,
    val freeBytes: Long?,
)
