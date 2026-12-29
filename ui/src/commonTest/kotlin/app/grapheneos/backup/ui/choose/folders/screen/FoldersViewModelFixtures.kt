package app.grapheneos.backup.ui.choose.folders.screen

import app.grapheneos.backup.source.d2d.data.InventorySource
import app.grapheneos.backup.source.d2d.data.model.CategoryInventory
import app.grapheneos.backup.source.d2d.data.model.Folder
import app.grapheneos.backup.source.d2d.data.model.FolderPath
import app.grapheneos.backup.ui.choose.data.SelectionRepository
import app.grapheneos.backup.ui.choose.data.SelectionRepositoryImpl
import app.grapheneos.backup.ui.choose.data.inventoryUpdates
import app.grapheneos.backup.ui.choose.data.model.FolderCategory
import app.grapheneos.backup.ui.choose.data.photosInventory
import app.grapheneos.backup.ui.choose.data.sampleConnectionId
import app.grapheneos.backup.ui.choose.folders.screen.model.FolderUiModel
import app.grapheneos.backup.ui.choose.folders.screen.model.FoldersUiState
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.mock
import dev.mokkery.spy
import kotlin.test.assertIs
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.flow.receiveAsFlow

internal fun createFoldersViewModel(
    dispatcher: CoroutineDispatcher,
    category: FolderCategory = FolderCategory.PHOTOS,
    inventory: ReceiveChannel<List<CategoryInventory>> = inventoryUpdates(),
    selectionRepository: SelectionRepository = spy<SelectionRepository>(SelectionRepositoryImpl()),
): FoldersViewModel {
    val inventorySource = mock<InventorySource> {
        every { observeInventory() } returns inventory.receiveAsFlow()
    }

    return FoldersViewModel(
        connectionId = sampleConnectionId,
        category = category,
        inventorySource = inventorySource,
        selectionRepository = selectionRepository,
        mainDispatcher = dispatcher,
    )
}

internal val everyPhotoFolderChecked = photoFoldersWith(
    checkedPaths = photosInventory.folders.map(Folder::path).toSet(),
)

internal val everyPhotoFolderUnchecked = photoFoldersWith(checkedPaths = emptySet())

internal fun photoFoldersWith(checkedPaths: Set<FolderPath?>): FoldersUiState.Counted {
    return FoldersUiState.Counted(
        folders = photosInventory.folders
            .map { folder ->
                FolderUiModel(
                    path = folder.path,
                    hasRepeatedName = false,
                    itemCount = folder.itemCount,
                    sizeBytes = folder.sizeBytes,
                    checked = folder.path in checkedPaths,
                )
            }
            .toPersistentList(),
    )
}

internal fun FoldersViewModel.counted(): FoldersUiState.Counted {
    return assertIs<FoldersUiState.Counted>(value = uiState.value)
}

internal fun FoldersViewModel.countedFolders(): List<FolderUiModel> {
    return counted().folders
}
