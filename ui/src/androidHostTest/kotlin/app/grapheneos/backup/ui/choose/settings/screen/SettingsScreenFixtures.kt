package app.grapheneos.backup.ui.choose.settings.screen

import androidx.compose.ui.test.ComposeUiTest
import app.grapheneos.backup.ui.choose.category.screen.model.CategoryEffect
import app.grapheneos.backup.ui.choose.settings.screen.model.SettingsUiState
import app.grapheneos.backup.ui.core.DeviceTheme
import app.grapheneos.backup.ui.navigation.WindowLayout
import app.grapheneos.backup.ui.navigation.compactLayout
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow

internal fun createSettingsScreenModel(
    initialUiState: SettingsUiState,
    effects: Flow<CategoryEffect> = emptyFlow(),
): SettingsScreenModel {
    val screenModel = mockk<SettingsScreenModel>(relaxed = true)

    every { screenModel.uiState } returns MutableStateFlow(value = initialUiState)
    every { screenModel.effects } returns effects

    return screenModel
}

internal fun ComposeUiTest.setSettingsScreen(
    screenModel: SettingsScreenModel,
    layout: WindowLayout = compactLayout,
    onBackClick: () -> Unit = {},
    onPhoneDisconnect: () -> Unit = {},
    onInventoryFail: () -> Unit = {},
) {
    setContent {
        DeviceTheme {
            SettingsScreen(
                screenModel = screenModel,
                layout = layout,
                onBackClick = onBackClick,
                onPhoneDisconnect = onPhoneDisconnect,
                onInventoryFail = onInventoryFail,
            )
        }
    }
}
