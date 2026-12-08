package app.grapheneos.backup.ui.connect.screen

import androidx.compose.ui.test.ComposeUiTest
import app.grapheneos.backup.ui.connect.screen.model.ConnectEffect
import app.grapheneos.backup.ui.connect.screen.model.ConnectUiState
import app.grapheneos.backup.ui.connect.screen.model.TransferStage
import app.grapheneos.backup.ui.core.DeviceTheme
import app.grapheneos.backup.ui.navigation.WindowLayout
import io.mockk.every
import io.mockk.mockk
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow

internal val choosing = ConnectUiState.Choose(
    phones = persistentListOf(firstPhone, secondPhone),
    selected = firstPhone,
)

internal val declined = ConnectUiState.Declined(request = firstPhoneConfirmRequest)
internal val accessAgain = ConnectUiState.AccessAgain(request = firstPhoneConfirmRequest)

internal val confirming = ConnectUiState.Connected(
    phone = firstPhone,
    stage = TransferStage.Confirm,
)

internal val reading = ConnectUiState.Connected(
    phone = firstPhone,
    stage = TransferStage.Reading,
)

internal fun createConnectScreenModel(
    initialUiState: ConnectUiState,
    effects: Flow<ConnectEffect> = emptyFlow(),
): ConnectScreenModel {
    val screenModel = mockk<ConnectScreenModel>(relaxed = true)

    every { screenModel.uiState } returns MutableStateFlow(value = initialUiState)
    every { screenModel.effects } returns effects

    return screenModel
}

/** Shows the screen in [layout]; the default layout fits the window of the class qualifiers. */
internal fun ComposeUiTest.setConnectScreen(
    screenModel: ConnectScreenModel,
    layout: WindowLayout = WindowLayout.Expanded,
    short: Boolean = false,
    onCloseClick: () -> Unit = {},
    onInventoryReady: () -> Unit = {},
) {
    setContent {
        DeviceTheme {
            ConnectScreen(
                screenModel = screenModel,
                layout = layout,
                short = short,
                onCloseClick = onCloseClick,
                onInventoryReady = onInventoryReady,
            )
        }
    }
}
