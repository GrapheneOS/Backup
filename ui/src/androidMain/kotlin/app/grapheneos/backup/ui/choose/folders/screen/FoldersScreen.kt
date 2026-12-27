package app.grapheneos.backup.ui.choose.folders.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.grapheneos.backup.ui.choose.category.component.CollectCategoryEffects
import app.grapheneos.backup.ui.choose.data.model.FolderCategory
import app.grapheneos.backup.ui.core.DeviceTheme
import app.grapheneos.backup.ui.core.PreviewDeviceSizes
import app.grapheneos.backup.ui.navigation.WindowLayout
import app.grapheneos.backup.ui.navigation.currentWindowLayout

@Composable
internal fun FoldersScreen(
    category: FolderCategory,
    screenModel: FoldersScreenModel,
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

    FoldersContent(
        category = category,
        state = uiState,
        layout = layout,
        onBackClick = onBackClick,
        onSelectAllClick = screenModel::onSelectAllClick,
        onFolderCheckedChange = screenModel::onFolderCheckedChange,
        modifier = modifier,
    )
}

@PreviewDeviceSizes
@Composable
private fun FoldersScreenSizesPreview() {
    DeviceTheme {
        FoldersContent(
            category = FolderCategory.PHOTOS,
            state = PreviewPhotoFolders,
            layout = currentWindowLayout(),
            onBackClick = {},
            onSelectAllClick = {},
            onFolderCheckedChange = { _, _ -> },
        )
    }
}
