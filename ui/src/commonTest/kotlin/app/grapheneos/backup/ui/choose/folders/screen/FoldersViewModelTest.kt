package app.grapheneos.backup.ui.choose.folders.screen

import app.cash.turbine.test
import app.grapheneos.backup.source.d2d.data.model.CategoryInventory
import app.grapheneos.backup.source.d2d.data.model.Folder
import app.grapheneos.backup.source.d2d.data.model.FolderPath
import app.grapheneos.backup.source.d2d.data.model.InventoryReadException
import app.grapheneos.backup.source.d2d.data.model.PhoneDisconnectedException
import app.grapheneos.backup.ui.choose.category.screen.model.CategoryEffect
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
import app.grapheneos.backup.ui.choose.folders.screen.model.FoldersUiState
import app.grapheneos.backup.ui.testutil.runViewModelTest
import dev.mokkery.spy
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.runCurrent

internal class FoldersViewModelTest {
    @Test
    fun init_inventoryCounted_startsWithSavedSelection(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val selectionRepository = spy<SelectionRepository>(SelectionRepositoryImpl())
            selectionRepository.setPhotosChecked(checked = false)
            inventory.send(fullInventory)

            val viewModel = createFoldersViewModel(
                dispatcher = dispatcher,
                inventory = inventory,
                selectionRepository = selectionRepository,
            )

            // The screen draws its first frame before the dispatcher runs, so no runCurrent() here.
            assertEquals(expected = everyPhotoFolderUnchecked, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun init_categoryOff_showsEveryFolderOff(): TestResult {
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

            assertEquals(expected = everyPhotoFolderUnchecked, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun inventory_onlyFilesCounted_keepsCountingPhotos(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createFoldersViewModel(
                dispatcher = dispatcher,
                category = FolderCategory.PHOTOS,
                inventory = inventory,
            )

            inventory.send(listOf(filesInventory))
            runCurrent()

            assertEquals(expected = FoldersUiState.Counting, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun inventory_onlyPhotosCounted_keepsCountingFiles(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createFoldersViewModel(
                dispatcher = dispatcher,
                category = FolderCategory.FILES,
                inventory = inventory,
            )

            inventory.send(listOf(photosInventory))
            runCurrent()

            assertEquals(expected = FoldersUiState.Counting, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun inventory_photosCounted_showsEveryPhotoFolderChecked(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createFoldersViewModel(
                dispatcher = dispatcher,
                category = FolderCategory.PHOTOS,
                inventory = inventory,
            )

            inventory.send(fullInventory)
            runCurrent()

            assertEquals(expected = everyPhotoFolderChecked, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun inventory_filesCounted_listsLargestFolderFirst(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createFoldersViewModel(
                dispatcher = dispatcher,
                category = FolderCategory.FILES,
                inventory = inventory,
            )

            inventory.send(fullInventory)
            runCurrent()

            assertEquals(
                expected = listOf(
                    FolderPath(value = "Download"),
                    FolderPath(value = "Documents"),
                    null,
                ),
                actual = viewModel.countedFolders().map(FolderUiModel::path),
            )
        }
    }

    @Test
    fun inventory_foldersOfSameSize_listsThemByPath(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createFoldersViewModel(dispatcher = dispatcher, inventory = inventory)

            inventory.send(photosIn(paths = listOf(screenshotsPath, cameraPath)))
            runCurrent()

            assertEquals(
                expected = listOf(cameraPath, screenshotsPath),
                actual = viewModel.countedFolders().map(FolderUiModel::path),
            )
        }
    }

    @Test
    fun inventory_foldersWithSameName_marksOnlyThemAsRepeated(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createFoldersViewModel(dispatcher = dispatcher, inventory = inventory)
            val otherScreenshotsPath = FolderPath(value = "DCIM/Screenshots")

            inventory.send(
                photosIn(paths = listOf(cameraPath, screenshotsPath, otherScreenshotsPath)),
            )
            runCurrent()

            assertEquals(
                expected = setOf(screenshotsPath, otherScreenshotsPath),
                actual = viewModel.countedFolders()
                    .filter(FolderUiModel::hasRepeatedName)
                    .map(FolderUiModel::path)
                    .toSet(),
            )
        }
    }

    @Test
    fun inventory_noFolders_showsNoFolders(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createFoldersViewModel(dispatcher = dispatcher, inventory = inventory)

            inventory.send(photosIn(paths = emptyList()))
            runCurrent()

            assertEquals(expected = FoldersUiState.NoFolders, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun inventory_updatedAfterFolderOff_keepsFolderOff(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createFoldersViewModel(dispatcher = dispatcher, inventory = inventory)
            inventory.send(listOf(photosInventory))
            runCurrent()
            viewModel.onFolderCheckedChange(path = cameraPath, checked = false)

            inventory.send(fullInventory)
            runCurrent()

            assertEquals(
                expected = photoFoldersWith(checkedPaths = setOf(screenshotsPath)),
                actual = viewModel.uiState.value,
            )
        }
    }

    @Test
    fun inventory_phoneDisconnected_sendsPhoneDisconnected(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createFoldersViewModel(dispatcher = dispatcher, inventory = inventory)

            inventory.close(cause = PhoneDisconnectedException())

            viewModel.effects.test {
                assertEquals(expected = CategoryEffect.PhoneDisconnected, actual = awaitItem())
            }
        }
    }

    @Test
    fun inventory_readFailed_sendsInventoryFailed(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createFoldersViewModel(dispatcher = dispatcher, inventory = inventory)

            inventory.close(cause = InventoryReadException())

            viewModel.effects.test {
                assertEquals(expected = CategoryEffect.InventoryFailed, actual = awaitItem())
            }
        }
    }

    @Test
    fun inventory_phoneDisconnectedAfterCounted_sendsPhoneDisconnected(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createFoldersViewModel(dispatcher = dispatcher, inventory = inventory)
            inventory.send(fullInventory)
            runCurrent()

            inventory.close(cause = PhoneDisconnectedException())

            viewModel.effects.test {
                assertEquals(expected = CategoryEffect.PhoneDisconnected, actual = awaitItem())
            }
        }
    }

    @Test
    fun inventory_readFailedAfterCounted_sendsInventoryFailed(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createFoldersViewModel(dispatcher = dispatcher, inventory = inventory)
            inventory.send(fullInventory)
            runCurrent()

            inventory.close(cause = InventoryReadException())

            viewModel.effects.test {
                assertEquals(expected = CategoryEffect.InventoryFailed, actual = awaitItem())
            }
        }
    }

    private fun photosIn(paths: List<FolderPath>): List<CategoryInventory> {
        val folders = paths.map { path -> Folder(path = path, itemCount = 1, sizeBytes = 100) }

        return listOf(CategoryInventory.Photos(folders = folders))
    }
}
