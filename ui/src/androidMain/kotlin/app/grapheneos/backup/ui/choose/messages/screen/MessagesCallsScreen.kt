package app.grapheneos.backup.ui.choose.messages.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.grapheneos.backup.ui.choose.messages.component.PreviewMessagesCallsUiState
import app.grapheneos.backup.ui.choose.messages.screen.model.MessagesCallsEffect
import app.grapheneos.backup.ui.core.DeviceTheme
import app.grapheneos.backup.ui.core.PreviewDeviceSizes
import app.grapheneos.backup.ui.navigation.WindowLayout
import app.grapheneos.backup.ui.navigation.currentWindowLayout

@Composable
internal fun MessagesCallsScreen(
    screenModel: MessagesCallsScreenModel,
    layout: WindowLayout,
    onBackClick: () -> Unit,
    onPhoneDisconnect: () -> Unit,
    onInventoryFail: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by screenModel.uiState.collectAsStateWithLifecycle()
    val currentOnPhoneDisconnect by rememberUpdatedState(
        newValue = onPhoneDisconnect,
    )
    val currentOnInventoryFail by rememberUpdatedState(
        newValue = onInventoryFail,
    )

    LaunchedEffect(
        key1 = screenModel,
    ) {
        screenModel.effects.collect { effect ->
            when (effect) {
                MessagesCallsEffect.PhoneDisconnected -> currentOnPhoneDisconnect()
                MessagesCallsEffect.InventoryFailed -> currentOnInventoryFail()
            }
        }
    }

    MessagesCallsContent(
        state = uiState,
        layout = layout,
        onBackClick = onBackClick,
        onPartCheckedChange = screenModel::onPartCheckedChange,
        modifier = modifier,
    )
}

@PreviewDeviceSizes
@Composable
private fun MessagesCallsScreenSizesPreview() {
    DeviceTheme {
        MessagesCallsContent(
            state = PreviewMessagesCallsUiState,
            layout = currentWindowLayout(),
            onBackClick = {},
            onPartCheckedChange = { _, _ -> },
        )
    }
}
