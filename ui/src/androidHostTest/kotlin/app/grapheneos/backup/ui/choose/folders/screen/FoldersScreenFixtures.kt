package app.grapheneos.backup.ui.choose.folders.screen

import androidx.compose.ui.test.ComposeUiTest
import app.grapheneos.backup.ui.choose.category.screen.model.CategoryEffect
import app.grapheneos.backup.ui.choose.data.model.FolderCategory
import app.grapheneos.backup.ui.choose.folders.screen.model.FolderUiModel
import app.grapheneos.backup.ui.choose.folders.screen.model.FoldersUiState
import app.grapheneos.backup.ui.core.DeviceTheme
import app.grapheneos.backup.ui.navigation.WindowLayout
import app.grapheneos.backup.ui.navigation.compactLayout
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.label_size_gigabytes
import io.mockk.every
import io.mockk.mockk
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import org.jetbrains.compose.resources.getString

private const val BYTES_PER_GIGABYTE = 1_000_000_000.0

internal fun countedFolders(vararg folders: FolderUiModel): FoldersUiState.Counted {
    return FoldersUiState.Counted(folders = persistentListOf(elements = folders))
}

internal fun createFoldersScreenModel(
    initialUiState: FoldersUiState,
    effects: Flow<CategoryEffect> = emptyFlow(),
): FoldersScreenModel {
    val screenModel = mockk<FoldersScreenModel>(relaxed = true)

    every { screenModel.uiState } returns MutableStateFlow(value = initialUiState)
    every { screenModel.effects } returns effects

    return screenModel
}

internal suspend fun gigabytesText(bytes: Long): String {
    return getString(Res.string.label_size_gigabytes, (bytes / BYTES_PER_GIGABYTE).toString())
}

internal fun ComposeUiTest.setFoldersScreen(
    screenModel: FoldersScreenModel,
    category: FolderCategory = FolderCategory.PHOTOS,
    layout: WindowLayout = compactLayout,
    onBackClick: () -> Unit = {},
    onPhoneDisconnect: () -> Unit = {},
    onInventoryFail: () -> Unit = {},
) {
    setContent {
        DeviceTheme {
            FoldersScreen(
                category = category,
                screenModel = screenModel,
                layout = layout,
                onBackClick = onBackClick,
                onPhoneDisconnect = onPhoneDisconnect,
                onInventoryFail = onInventoryFail,
            )
        }
    }
}
