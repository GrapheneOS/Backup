package app.grapheneos.backup.ui.choose.settings.screen

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import app.grapheneos.backup.source.d2d.data.model.SettingsGroup
import app.grapheneos.backup.ui.choose.category.component.CategoryScaffold
import app.grapheneos.backup.ui.choose.settings.component.CountingRow
import app.grapheneos.backup.ui.choose.settings.component.PreviewSettingsGroups
import app.grapheneos.backup.ui.choose.settings.component.SettingsGroupList
import app.grapheneos.backup.ui.choose.settings.screen.model.SettingsUiState
import app.grapheneos.backup.ui.common.components.PlainNote
import app.grapheneos.backup.ui.common.icons.InfoIcon
import app.grapheneos.backup.ui.common.icons.ShieldIcon
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import app.grapheneos.backup.ui.core.PreviewPhoneWindow
import app.grapheneos.backup.ui.navigation.WindowLayout
import app.grapheneos.backup.ui.navigation.WindowWidthClass
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.cat_settings
import app.grapheneos.backup.ui.resources.settings_nothing_supported
import app.grapheneos.backup.ui.resources.settings_security_body
import app.grapheneos.backup.ui.resources.settings_security_title

private val PreviewPhoneLayout = WindowLayout(
    widthClass = WindowWidthClass.Compact,
    short = false,
)

@Composable
internal fun SettingsContent(
    state: SettingsUiState,
    layout: WindowLayout,
    onBackClick: () -> Unit,
    onGroupCheckedChange: (SettingsGroup, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    CategoryScaffold(
        title = Res.string.cat_settings,
        layout = layout,
        onBackClick = onBackClick,
        modifier = modifier,
    ) {
        when (state) {
            SettingsUiState.Counting -> {
                CountingRow(
                    modifier = Modifier
                        .fillMaxWidth(),
                )
            }

            SettingsUiState.NothingSupported -> {
                PlainNote(
                    icon = InfoIcon,
                    text = Res.string.settings_nothing_supported,
                    modifier = Modifier
                        .fillMaxWidth(),
                )
            }

            is SettingsUiState.Counted -> {
                SettingsGroupList(
                    groups = state.groups,
                    onGroupCheckedChange = onGroupCheckedChange,
                )
            }
        }

        PlainNote(
            icon = ShieldIcon,
            text = Res.string.settings_security_body,
            modifier = Modifier
                .fillMaxWidth(),
            title = Res.string.settings_security_title,
        )
    }
}

@PreviewPhoneWindow
@Composable
private fun SettingsContentPreview() {
    PreviewSettingsContent(
        state = SettingsUiState.Counted(groups = PreviewSettingsGroups),
    )
}

@PreviewPhoneWindow
@Composable
private fun SettingsContentNothingSupportedPreview() {
    PreviewSettingsContent(
        state = SettingsUiState.NothingSupported,
    )
}

@Composable
private fun PreviewSettingsContent(
    state: SettingsUiState,
    modifier: Modifier = Modifier,
) {
    BackupPreviewTheme(
        modifier = modifier,
    ) {
        SettingsContent(
            state = state,
            layout = PreviewPhoneLayout,
            onBackClick = {},
            onGroupCheckedChange = { _, _ -> },
        )
    }
}
