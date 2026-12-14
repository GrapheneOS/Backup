package app.grapheneos.backup.ui.connect.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.grapheneos.backup.source.d2d.data.model.PhoneId
import app.grapheneos.backup.source.d2d.data.model.SourcePhone
import app.grapheneos.backup.ui.connect.screen.model.ConnectEffect
import app.grapheneos.backup.ui.connect.screen.model.ConnectUiState
import app.grapheneos.backup.ui.connect.screen.model.TransferStage
import app.grapheneos.backup.ui.core.DeviceTheme
import app.grapheneos.backup.ui.core.PreviewDeviceSizes
import app.grapheneos.backup.ui.navigation.WindowLayout
import app.grapheneos.backup.ui.navigation.currentWindowIsShort
import app.grapheneos.backup.ui.navigation.currentWindowLayout
import kotlinx.collections.immutable.persistentListOf

private val PreviewPhone = SourcePhone(
    id = PhoneId(value = "1"),
    name = "Galaxy S21",
)

private val PreviewOtherPhone = SourcePhone(
    id = PhoneId(value = "2"),
    name = "Galaxy A54",
)

@Composable
internal fun ConnectScreen(
    screenModel: ConnectScreenModel,
    layout: WindowLayout,
    short: Boolean,
    onCloseClick: () -> Unit,
    onInventoryReady: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by screenModel.uiState.collectAsStateWithLifecycle()
    val currentOnInventoryReady by rememberUpdatedState(
        newValue = onInventoryReady,
    )

    LaunchedEffect(
        key1 = screenModel,
    ) {
        screenModel.effects.collect { effect ->
            when (effect) {
                ConnectEffect.InventoryReady -> currentOnInventoryReady()
            }
        }
    }

    ConnectContent(
        state = uiState,
        expanded = layout == WindowLayout.Expanded,
        short = short,
        onCloseClick = onCloseClick,
        onPhoneClick = screenModel::onPhoneClick,
        onContinueClick = screenModel::onContinueClick,
        onSearchAgainClick = screenModel::onSearchAgainClick,
        onCheckCableClick = screenModel::onCheckCableClick,
        onAllowAgainClick = screenModel::onAllowAgainClick,
        modifier = modifier,
    )
}

@PreviewDeviceSizes
@Composable
private fun ConnectScreenNotFoundSizesPreview() {
    PreviewConnectScreen(
        state = ConnectUiState.NotFound,
    )
}

// Two narrow panes, between the 600dp and 840dp breakpoints.
@Preview(
    name = "Small phone landscape",
    widthDp = 640,
    heightDp = 360,
)
@Composable
private fun ConnectScreenNotFoundSmallPhonePreview() {
    PreviewConnectScreen(
        state = ConnectUiState.NotFound,
    )
}

@PreviewDeviceSizes
@Composable
private fun ConnectScreenChooseSizesPreview() {
    PreviewConnectScreen(
        state = ConnectUiState.Choose(
            phones = persistentListOf(PreviewPhone, PreviewOtherPhone),
            selected = PreviewPhone,
        ),
    )
}

@PreviewDeviceSizes
@Composable
private fun ConnectScreenDeclinedSizesPreview() {
    PreviewConnectScreen(
        state = ConnectUiState.Declined(
            request = ConnectUiState.Permission(
                phone = PreviewPhone,
                next = TransferStage.Confirm,
            ),
        ),
    )
}

@PreviewDeviceSizes
@Composable
private fun ConnectScreenConfirmSizesPreview() {
    PreviewConnectScreen(
        state = ConnectUiState.Connected(
            phone = PreviewPhone,
            stage = TransferStage.Confirm,
        ),
    )
}

@Composable
private fun PreviewConnectScreen(
    state: ConnectUiState,
    modifier: Modifier = Modifier,
) {
    DeviceTheme {
        ConnectContent(
            state = state,
            expanded = currentWindowLayout() == WindowLayout.Expanded,
            short = currentWindowIsShort(),
            onCloseClick = {},
            onPhoneClick = {},
            onContinueClick = {},
            onSearchAgainClick = {},
            onCheckCableClick = {},
            onAllowAgainClick = {},
            modifier = modifier,
        )
    }
}
