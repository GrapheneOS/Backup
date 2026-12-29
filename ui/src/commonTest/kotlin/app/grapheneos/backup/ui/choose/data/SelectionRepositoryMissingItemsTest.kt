package app.grapheneos.backup.ui.choose.data

import app.cash.turbine.test
import app.grapheneos.backup.source.d2d.data.model.CategoryInventory
import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.source.d2d.data.model.FolderPath
import app.grapheneos.backup.source.d2d.data.model.SettingsGroup
import app.grapheneos.backup.ui.choose.data.model.DataSelection
import app.grapheneos.backup.ui.choose.data.model.FolderCategory
import app.grapheneos.backup.ui.choose.data.model.ItemSelection
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.runTest

internal class SelectionRepositoryMissingItemsTest {
    @Test
    fun dropMissingItems_onlySelectedPhotoFolderGone_switchesPhotosOff(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.selectOnlyScreenshots()
            repository.dropMissingItems(
                connectionId = sampleConnectionId,
                counted = listOf(onlyCameraInventory),
            )

            repository.observeSelection(connectionId = sampleConnectionId).test {
                assertEquals(
                    expected = DataSelection(
                        checkedCategories = everyCategoryButPhotos,
                        photos = ItemSelection.Only(items = emptySet()),
                    ),
                    actual = awaitItem(),
                )
            }
        }
    }

    @Test
    fun dropMissingItems_onlySelectedFileFolderGone_switchesFilesOff(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.setFoldersChecked(
                connectionId = sampleConnectionId,
                category = FolderCategory.FILES,
                paths = setOf(null),
                checked = false,
                allPaths = setOf(null, documentsPath),
            )
            repository.dropMissingItems(
                connectionId = sampleConnectionId,
                counted = listOf(
                    CategoryInventory.Files(
                        folders = filesInventory.folders.filter { folder -> folder.path == null },
                    ),
                ),
            )

            repository.observeSelection(connectionId = sampleConnectionId).test {
                assertEquals(
                    expected = DataSelection(
                        checkedCategories = DataCategory.entries.toSet() - DataCategory.FILES,
                        files = ItemSelection.Only(items = emptySet()),
                    ),
                    actual = awaitItem(),
                )
            }
        }
    }

    @Test
    fun dropMissingItems_onlySelectedGroupGone_switchesSettingsOff(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.setSettingsGroupChecked(
                connectionId = sampleConnectionId,
                group = SettingsGroup.APPEARANCE,
                checked = false,
                supportedGroups = SettingsGroup.entries.toSet(),
            )
            repository.dropMissingItems(
                connectionId = sampleConnectionId,
                counted = listOf(
                    CategoryInventory.Settings(
                        groupBytes = mapOf(SettingsGroup.APPEARANCE to 600L),
                    ),
                ),
            )

            repository.observeSelection(connectionId = sampleConnectionId).test {
                assertEquals(
                    expected = DataSelection(
                        checkedCategories = everyCategoryButSettings,
                        settings = ItemSelection.Only(items = emptySet()),
                    ),
                    actual = awaitItem(),
                )
            }
        }
    }

    @Test
    fun dropMissingItems_oneOfSelectedFoldersGone_keepsTheOther(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()
            val moviesPath = FolderPath(value = "Movies")

            repository.setFoldersChecked(
                connectionId = sampleConnectionId,
                category = FolderCategory.PHOTOS,
                paths = setOf(cameraPath),
                checked = false,
                allPaths = setOf(cameraPath, screenshotsPath, moviesPath),
            )
            repository.dropMissingItems(
                connectionId = sampleConnectionId,
                counted = listOf(photosInventory),
            )

            repository.observeSelection(connectionId = sampleConnectionId).test {
                assertEquals(
                    expected = DataSelection(photos = onlyScreenshots),
                    actual = awaitItem(),
                )
            }
        }
    }

    @Test
    fun dropMissingItems_everythingSelected_keepsEverything(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.dropMissingItems(
                connectionId = sampleConnectionId,
                counted = fullInventory,
            )

            repository.observeSelection(connectionId = sampleConnectionId).test {
                assertEquals(expected = DataSelection(), actual = awaitItem())
            }
        }
    }

    @Test
    fun dropMissingItems_photosStillCounting_keepsSelectedFolders(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.selectOnlyScreenshots()
            repository.dropMissingItems(
                connectionId = sampleConnectionId,
                counted = listOf(filesInventory),
            )

            repository.observeSelection(connectionId = sampleConnectionId).test {
                assertEquals(
                    expected = DataSelection(photos = onlyScreenshots),
                    actual = awaitItem(),
                )
            }
        }
    }

    @Test
    fun setCategoryChecked_onAfterSelectedFolderGoneWhileOff_selectsEverything(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.selectOnlyScreenshots()
            repository.setPhotosChecked(checked = false)
            repository.dropMissingItems(
                connectionId = sampleConnectionId,
                counted = listOf(onlyCameraInventory),
            )
            repository.setPhotosChecked(checked = true)

            repository.observeSelection(connectionId = sampleConnectionId).test {
                assertEquals(expected = DataSelection(), actual = awaitItem())
            }
        }
    }

    private companion object {
        val documentsPath = FolderPath(value = "Documents")
    }
}
