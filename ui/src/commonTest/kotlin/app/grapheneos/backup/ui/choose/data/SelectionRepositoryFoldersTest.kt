package app.grapheneos.backup.ui.choose.data

import app.cash.turbine.test
import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.source.d2d.data.model.Folder
import app.grapheneos.backup.source.d2d.data.model.FolderPath
import app.grapheneos.backup.ui.choose.data.model.DataSelection
import app.grapheneos.backup.ui.choose.data.model.FolderCategory
import app.grapheneos.backup.ui.choose.data.model.ItemSelection
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.runTest

internal class SelectionRepositoryFoldersTest {
    @Test
    fun setFoldersChecked_photoFolderOff_leavesItOut(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.setPhotoFoldersChecked(paths = setOf(cameraPath), checked = false)

            repository.observeSelection(connectionId = sampleConnectionId).test {
                assertEquals(
                    expected = DataSelection(photos = onlyScreenshots),
                    actual = awaitItem(),
                )
            }
        }
    }

    @Test
    fun setFoldersChecked_filesOutsideFoldersOff_leavesThemOut(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.setFoldersChecked(
                connectionId = sampleConnectionId,
                category = FolderCategory.FILES,
                paths = setOf(null),
                checked = false,
                allPaths = everyFilePath,
            )

            repository.observeSelection(connectionId = sampleConnectionId).test {
                assertEquals(
                    expected = DataSelection(
                        files = ItemSelection.Only(items = everyFilePath - null),
                    ),
                    actual = awaitItem(),
                )
            }
        }
    }

    @Test
    fun setFoldersChecked_folderOnAgain_selectsEverything(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.setPhotoFoldersChecked(paths = setOf(cameraPath), checked = false)
            repository.setPhotoFoldersChecked(paths = setOf(cameraPath), checked = true)

            repository.observeSelection(connectionId = sampleConnectionId).test {
                assertEquals(expected = DataSelection(), actual = awaitItem())
            }
        }
    }

    @Test
    fun setFoldersChecked_everyFolderOff_switchesCategoryOff(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.setPhotoFoldersChecked(paths = everyPhotoPath, checked = false)

            repository.observeSelection(connectionId = sampleConnectionId).test {
                assertEquals(expected = nothingInPhotos, actual = awaitItem())
            }
        }
    }

    @Test
    fun setFoldersChecked_onWhileCategoryOff_selectsOnlyThatFolder(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.setPhotosChecked(checked = false)
            repository.setPhotoFoldersChecked(paths = setOf(screenshotsPath), checked = true)

            repository.observeSelection(connectionId = sampleConnectionId).test {
                assertEquals(
                    expected = DataSelection(photos = onlyScreenshots),
                    actual = awaitItem(),
                )
            }
        }
    }

    @Test
    fun setFoldersChecked_everyFolderOnWhileCategoryOff_selectsEverything(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.setPhotoFoldersChecked(paths = setOf(cameraPath), checked = false)
            repository.setPhotosChecked(checked = false)
            repository.setPhotoFoldersChecked(paths = everyPhotoPath, checked = true)

            repository.observeSelection(connectionId = sampleConnectionId).test {
                assertEquals(expected = DataSelection(), actual = awaitItem())
            }
        }
    }

    @Test
    fun setCategoryChecked_offAndOnAgain_keepsPhotoFolders(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.setPhotoFoldersChecked(paths = setOf(cameraPath), checked = false)
            repository.setPhotosChecked(checked = false)
            repository.setPhotosChecked(checked = true)

            repository.observeSelection(connectionId = sampleConnectionId).test {
                assertEquals(
                    expected = DataSelection(photos = onlyScreenshots),
                    actual = awaitItem(),
                )
            }
        }
    }

    @Test
    fun setCategoryChecked_photosOnWithEveryFolderOff_selectsEveryFolder(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.setPhotoFoldersChecked(paths = everyPhotoPath, checked = false)
            repository.setPhotosChecked(checked = true)

            repository.observeSelection(connectionId = sampleConnectionId).test {
                assertEquals(expected = DataSelection(), actual = awaitItem())
            }
        }
    }

    @Test
    fun setCategoryChecked_filesOnWithEveryFolderOff_selectsEveryFolder(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.setFoldersChecked(
                connectionId = sampleConnectionId,
                category = FolderCategory.FILES,
                paths = everyFilePath,
                checked = false,
                allPaths = everyFilePath,
            )
            repository.setCategoryChecked(
                connectionId = sampleConnectionId,
                category = DataCategory.FILES,
                checked = true,
            )

            repository.observeSelection(connectionId = sampleConnectionId).test {
                assertEquals(expected = DataSelection(), actual = awaitItem())
            }
        }
    }

    @Test
    fun setCategoryChecked_filesOn_keepsPhotosEmpty(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.setPhotoFoldersChecked(paths = everyPhotoPath, checked = false)
            repository.setCategoryChecked(
                connectionId = sampleConnectionId,
                category = DataCategory.FILES,
                checked = true,
            )

            repository.observeSelection(connectionId = sampleConnectionId).test {
                assertEquals(expected = nothingInPhotos, actual = awaitItem())
            }
        }
    }

    private fun SelectionRepository.setPhotoFoldersChecked(
        paths: Set<FolderPath?>,
        checked: Boolean,
    ) {
        setFoldersChecked(
            connectionId = sampleConnectionId,
            category = FolderCategory.PHOTOS,
            paths = paths,
            checked = checked,
            allPaths = everyPhotoPath,
        )
    }

    private companion object {
        val everyPhotoPath = photosInventory.folders.map(Folder::path).toSet()

        val everyFilePath = filesInventory.folders.map(Folder::path).toSet()

        val nothingInPhotos = DataSelection(
            checkedCategories = everyCategoryButPhotos,
            photos = ItemSelection.Only(items = emptySet()),
        )
    }
}
