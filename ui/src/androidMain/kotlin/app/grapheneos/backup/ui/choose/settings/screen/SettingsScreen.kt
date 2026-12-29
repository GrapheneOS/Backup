package app.grapheneos.backup.ui.choose.settings.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.grapheneos.backup.ui.choose.category.component.CollectCategoryEffects
import app.grapheneos.backup.ui.choose.settings.component.PreviewSettingsGroups
import app.grapheneos.backup.ui.choose.settings.screen.model.SettingsUiState
import app.grapheneos.backup.ui.core.DeviceTheme
import app.grapheneos.backup.ui.core.PreviewDeviceSizes
import app.grapheneos.backup.ui.navigation.WindowLayout
import app.grapheneos.backup.ui.navigation.currentWindowLayout

@Composable
internal fun SettingsScreen(
    screenModel: SettingsScreenModel,
    layout: WindowLayout,
    onBackClick: () -> Unit,
    onPhoneDisconnect: () -> Unit,
    onInventoryFail: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by screenModel.uiState.collectAsStateWithLifecycle()

    CollectCategoryEffects(
        effects = screenModel.effects,
        onPhoneDisconnect = onPhoneDisconnect,
        onInventoryFail = onInventoryFail,
    )

    SettingsContent(
        state = uiState,
        layout = layout,
        onBackClick = onBackClick,
        onGroupCheckedChange = screenModel::onGroupCheckedChange,
        modifier = modifier,
    )
}

@PreviewDeviceSizes
@Composable
private fun SettingsScreenSizesPreview() {
    DeviceTheme {
        SettingsContent(
            state = SettingsUiState.Counted(groups = PreviewSettingsGroups),
            layout = currentWindowLayout(),
            onBackClick = {},
            onGroupCheckedChange = { _, _ -> },
        )
    }
}
