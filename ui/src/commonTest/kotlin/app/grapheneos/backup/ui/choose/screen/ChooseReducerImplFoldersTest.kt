package app.grapheneos.backup.ui.choose.screen

import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.source.d2d.data.model.Folder
import app.grapheneos.backup.source.d2d.data.model.FolderPath
import app.grapheneos.backup.ui.choose.data.FULL_INVENTORY_BYTES
import app.grapheneos.backup.ui.choose.data.cameraPath
import app.grapheneos.backup.ui.choose.data.everyCategoryButPhotos
import app.grapheneos.backup.ui.choose.data.filesInventory
import app.grapheneos.backup.ui.choose.data.model.DataSelection
import app.grapheneos.backup.ui.choose.data.model.ItemSelection
import app.grapheneos.backup.ui.choose.data.onlyScreenshots
import app.grapheneos.backup.ui.choose.data.photosInventory
import app.grapheneos.backup.ui.choose.data.screenshotsPath
import app.grapheneos.backup.ui.choose.screen.model.CategorySummary
import app.grapheneos.backup.ui.choose.screen.model.ChooseUiState
import app.grapheneos.backup.ui.choose.screen.model.StorageSelection
import kotlin.test.Test
import kotlin.test.assertEquals

internal class ChooseReducerImplFoldersTest {
    @Test
    fun onInventoryChange_photoFolderOff_summarizesSelectedFolders() {
        val state = countedWith(selection = DataSelection(photos = onlyScreenshots))

        assertEquals(
            expected = screenshotsSummary,
            actual = state.summaryOf(category = DataCategory.PHOTOS),
        )
    }

    @Test
    fun onInventoryChange_onlyFilesOutsideFoldersSelected_summarizesThem() {
        val state = countedWith(
            selection = DataSelection(files = ItemSelection.Only(items = setOf(null))),
        )
        val filesOutsideFolders = filesInventory.folders.folderWith(path = null)

        assertEquals(
            expected = CategorySummary.SomeFolders(
                folderCount = filesInventory.folders.size,
                selectedFolderCount = 1,
                sizeBytes = filesOutsideFolders.sizeBytes,
            ),
            actual = state.summaryOf(category = DataCategory.FILES),
        )
    }

    @Test
    fun onInventoryChange_photoFolderOff_leavesItsSizeOutOfStorage() {
        val state = countedWith(selection = DataSelection(photos = onlyScreenshots))
        val camera = photosInventory.folders.folderWith(path = cameraPath)

        assertEquals(
            expected = StorageSelection.Selected(
                bytes = FULL_INVENTORY_BYTES - camera.sizeBytes,
                freeSpaceFraction = null,
            ),
            actual = state.storage.selection,
        )
    }

    @Test
    fun onInventoryChange_photosOffWithFolderOff_keepsSummaryOfSelectedFolders() {
        val state = countedWith(
            selection = DataSelection(
                checkedCategories = everyCategoryButPhotos,
                photos = onlyScreenshots,
            ),
        )

        assertEquals(
            expected = screenshotsSummary,
            actual = state.summaryOf(category = DataCategory.PHOTOS),
        )
    }

    @Test
    fun onInventoryChange_everyPhotoFolderOff_summarizesEveryFolder() {
        val state = countedWith(
            selection = DataSelection(
                checkedCategories = everyCategoryButPhotos,
                photos = ItemSelection.Only(items = emptySet()),
            ),
        )

        assertEquals(
            expected = CategorySummary.Photos(
                count = photosInventory.folders.sumOf(Folder::itemCount),
                sizeBytes = photosInventory.sizeBytes,
            ),
            actual = state.summaryOf(category = DataCategory.PHOTOS),
        )
    }

    private fun ChooseUiState.Choosing.summaryOf(category: DataCategory): CategorySummary? {
        return categories.first { row -> row.category == category }.summary
    }

    private companion object {
        val screenshots = photosInventory.folders.folderWith(path = screenshotsPath)

        val screenshotsSummary = CategorySummary.SomeFolders(
            folderCount = photosInventory.folders.size,
            selectedFolderCount = 1,
            sizeBytes = screenshots.sizeBytes,
        )
    }
}

private fun List<Folder>.folderWith(path: FolderPath?): Folder {
    return first { folder -> folder.path == path }
}
