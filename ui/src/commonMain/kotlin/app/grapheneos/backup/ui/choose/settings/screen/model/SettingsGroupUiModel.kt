package app.grapheneos.backup.ui.choose.settings.screen.model

import androidx.compose.runtime.Immutable
import app.grapheneos.backup.source.d2d.data.model.SettingsGroup

@Immutable
internal data class SettingsGroupUiModel(
    val group: SettingsGroup,
    val checked: Boolean,
)
