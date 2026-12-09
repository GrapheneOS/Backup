package app.grapheneos.backup.ui.choose.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.ui.choose.screen.model.CategoryUiModel
import app.grapheneos.backup.ui.choose.screen.model.ChooseEffect
import app.grapheneos.backup.ui.choose.screen.model.ChooseUiState
import app.grapheneos.backup.ui.choose.screen.model.StorageSelection
import app.grapheneos.backup.ui.choose.screen.model.StorageUiModel
import app.grapheneos.backup.ui.core.DeviceTheme
import app.grapheneos.backup.ui.core.PreviewDeviceSizes
import app.grapheneos.backup.ui.navigation.WindowLayout
import app.grapheneos.backup.ui.navigation.currentWindowLayout
import kotlinx.collections.immutable.toPersistentList

@Composable
internal fun ChooseScreen(
    screenModel: ChooseScreenModel,
    layout: WindowLayout,
    onCategoryClick: (DataCategory) -> Unit,
    onStartTransfer: () -> Unit,
    onPhoneDisconnect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by screenModel.uiState.collectAsStateWithLifecycle()
    val currentOnStartTransfer by rememberUpdatedState(
        newValue = onStartTransfer,
    )
    val currentOnPhoneDisconnect by rememberUpdatedState(
        newValue = onPhoneDisconnect,
    )

    LaunchedEffect(
        key1 = screenModel,
    ) {
        screenModel.effects.collect { effect ->
            when (effect) {
                ChooseEffect.StartTransfer -> currentOnStartTransfer()
                ChooseEffect.PhoneDisconnected -> currentOnPhoneDisconnect()
            }
        }
    }

    ChooseContent(
        state = uiState,
        layout = layout,
        onCategoryClick = onCategoryClick,
        onCategoryCheckedChange = screenModel::onCategoryCheckedChange,
        onStartTransferClick = screenModel::onStartTransferClick,
        onTryAgainClick = screenModel::onTryAgainClick,
        modifier = modifier,
    )
}

@PreviewDeviceSizes
@Composable
private fun ChooseScreenSizesPreview() {
    DeviceTheme {
        ChooseContent(
            state = ChooseUiState.Choosing(
                categories = DataCategory.entries
                    .map { category ->
                        CategoryUiModel(
                            category = category,
                            checked = true,
                        )
                    }
                    .toPersistentList(),
                storage = StorageUiModel(
                    selection = StorageSelection.Counting,
                    freeBytes = 98_000_000_000,
                ),
                connected = true,
            ),
            layout = currentWindowLayout(),
            onCategoryClick = {},
            onCategoryCheckedChange = { _, _ -> },
            onStartTransferClick = {},
            onTryAgainClick = {},
        )
    }
}
