package app.grapheneos.backup.ui.choose.folders.screen

import app.grapheneos.backup.source.d2d.data.model.Folder
import app.grapheneos.backup.source.d2d.data.model.InventoryReadException
import app.grapheneos.backup.ui.choose.data.SelectionRepository
import app.grapheneos.backup.ui.choose.data.SelectionRepositoryImpl
import app.grapheneos.backup.ui.choose.data.cameraPath
import app.grapheneos.backup.ui.choose.data.filesInventory
import app.grapheneos.backup.ui.choose.data.fullInventory
import app.grapheneos.backup.ui.choose.data.inventoryUpdates
import app.grapheneos.backup.ui.choose.data.model.FolderCategory
import app.grapheneos.backup.ui.choose.data.photosInventory
import app.grapheneos.backup.ui.choose.data.screenshotsPath
import app.grapheneos.backup.ui.choose.data.setPhotosChecked
import app.grapheneos.backup.ui.choose.folders.screen.model.FolderUiModel
import app.grapheneos.backup.ui.testutil.runViewModelTest
import dev.mokkery.matcher.any
import dev.mokkery.spy
import dev.mokkery.verify
import dev.mokkery.verify.VerifyMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.runCurrent

internal class FoldersViewModelCheckedChangeTest {
    @Test
    fun folderCheckedChange_off_unchecksFolder(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createFoldersViewModel(dispatcher = dispatcher, inventory = inventory)
            inventory.send(fullInventory)
            runCurrent()

            viewModel.onFolderCheckedChange(path = cameraPath, checked = false)
            runCurrent()

            assertEquals(
                expected = photoFoldersWith(checkedPaths = setOf(screenshotsPath)),
                actual = viewModel.uiState.value,
            )
        }
    }

    @Test
    fun folderCheckedChange_off_leavesFolderOutOfSelectedCount(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createFoldersViewModel(dispatcher = dispatcher, inventory = inventory)
            inventory.send(fullInventory)
            runCurrent()

            viewModel.onFolderCheckedChange(path = cameraPath, checked = false)
            runCurrent()

            assertEquals(
                expected = photosInventory.folders.size - 1,
                actual = viewModel.counted().selectedCount,
            )
        }
    }

    @Test
    fun folderCheckedChange_off_leavesFolderOutOfSelectedBytes(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createFoldersViewModel(dispatcher = dispatcher, inventory = inventory)
            val camera = photosInventory.folders.first { folder -> folder.path == cameraPath }
            inventory.send(fullInventory)
            runCurrent()

            viewModel.onFolderCheckedChange(path = cameraPath, checked = false)
            runCurrent()

            assertEquals(
                expected = photosInventory.sizeBytes - camera.sizeBytes,
                actual = viewModel.counted().selectedBytes,
            )
        }
    }

    @Test
    fun folderCheckedChange_filesOutsideFoldersOff_unchecksOnlyThem(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createFoldersViewModel(
                dispatcher = dispatcher,
                category = FolderCategory.FILES,
                inventory = inventory,
            )
            inventory.send(fullInventory)
            runCurrent()

            viewModel.onFolderCheckedChange(path = null, checked = false)
            runCurrent()

            assertEquals(
                expected = filesInventory.folders.map(Folder::path).toSet() - null,
                actual = viewModel.countedFolders()
                    .filter(FolderUiModel::checked)
                    .map(FolderUiModel::path)
                    .toSet(),
            )
        }
    }

    @Test
    fun folderCheckedChange_onWhileCategoryOff_checksOnlyThatFolder(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val selectionRepository = spy<SelectionRepository>(SelectionRepositoryImpl())
            selectionRepository.setPhotosChecked(checked = false)
            val viewModel = createFoldersViewModel(
                dispatcher = dispatcher,
                inventory = inventory,
                selectionRepository = selectionRepository,
            )
            inventory.send(fullInventory)
            runCurrent()

            viewModel.onFolderCheckedChange(path = screenshotsPath, checked = true)
            runCurrent()

            assertEquals(
                expected = photoFoldersWith(checkedPaths = setOf(screenshotsPath)),
                actual = viewModel.uiState.value,
            )
        }
    }

    @Test
    fun selectAllClick_everyFolderChecked_unchecksThem(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createFoldersViewModel(dispatcher = dispatcher, inventory = inventory)
            inventory.send(fullInventory)
            runCurrent()

            viewModel.onSelectAllClick()
            runCurrent()

            assertEquals(expected = everyPhotoFolderUnchecked, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun selectAllClick_someFoldersChecked_checksEveryFolder(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createFoldersViewModel(dispatcher = dispatcher, inventory = inventory)
            inventory.send(fullInventory)
            runCurrent()
            viewModel.onFolderCheckedChange(path = cameraPath, checked = false)
            runCurrent()

            viewModel.onSelectAllClick()
            runCurrent()

            assertEquals(expected = everyPhotoFolderChecked, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun selectAllClick_everyFolderUnchecked_checksThem(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createFoldersViewModel(dispatcher = dispatcher, inventory = inventory)
            inventory.send(fullInventory)
            runCurrent()
            viewModel.onSelectAllClick()
            runCurrent()

            viewModel.onSelectAllClick()
            runCurrent()

            assertEquals(expected = everyPhotoFolderChecked, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun selectAllClick_everyFileFolderChecked_unchecksThem(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createFoldersViewModel(
                dispatcher = dispatcher,
                category = FolderCategory.FILES,
                inventory = inventory,
            )
            inventory.send(fullInventory)
            runCurrent()

            viewModel.onSelectAllClick()
            runCurrent()

            assertTrue(actual = viewModel.countedFolders().none(FolderUiModel::checked))
        }
    }

    @Test
    fun folderCheckedChange_afterReadFailed_unchecksFolder(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createFoldersViewModel(dispatcher = dispatcher, inventory = inventory)
            inventory.send(fullInventory)
            inventory.close(cause = InventoryReadException())
            runCurrent()

            viewModel.onFolderCheckedChange(path = cameraPath, checked = false)
            runCurrent()

            assertEquals(
                expected = photoFoldersWith(checkedPaths = setOf(screenshotsPath)),
                actual = viewModel.uiState.value,
            )
        }
    }

    @Test
    fun folderCheckedChange_whileCounting_changesNothing(): TestResult {
        return runViewModelTest { dispatcher ->
            val selectionRepository = spy<SelectionRepository>(SelectionRepositoryImpl())
            val viewModel = createFoldersViewModel(
                dispatcher = dispatcher,
                selectionRepository = selectionRepository,
            )

            viewModel.onFolderCheckedChange(path = cameraPath, checked = false)

            selectionRepository.verifyNoFolderChange()
        }
    }

    @Test
    fun selectAllClick_whileCounting_changesNothing(): TestResult {
        return runViewModelTest { dispatcher ->
            val selectionRepository = spy<SelectionRepository>(SelectionRepositoryImpl())
            val viewModel = createFoldersViewModel(
                dispatcher = dispatcher,
                selectionRepository = selectionRepository,
            )

            viewModel.onSelectAllClick()

            selectionRepository.verifyNoFolderChange()
        }
    }

    private fun SelectionRepository.verifyNoFolderChange() {
        verify(mode = VerifyMode.not) {
            setFoldersChecked(
                connectionId = any(),
                category = any(),
                paths = any(),
                checked = any(),
                allPaths = any(),
            )
        }
    }
}
