package app.grapheneos.backup.ui.choose.folders.component

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import app.grapheneos.backup.ui.choose.data.model.FolderCategory
import app.grapheneos.backup.ui.choose.folders.cameraFolder
import app.grapheneos.backup.ui.choose.folders.filesOutsideFolders
import app.grapheneos.backup.ui.choose.folders.moviesFolder
import app.grapheneos.backup.ui.choose.folders.screen.model.FolderUiModel
import app.grapheneos.backup.ui.core.DeviceTheme
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.files_folder_meta_one
import app.grapheneos.backup.ui.resources.files_folder_meta_other
import app.grapheneos.backup.ui.resources.files_root_row
import app.grapheneos.backup.ui.resources.label_size_gigabytes
import app.grapheneos.backup.ui.resources.label_size_megabytes
import app.grapheneos.backup.ui.resources.media_folder_meta_one
import app.grapheneos.backup.ui.resources.media_folder_meta_other
import app.grapheneos.backup.ui.resources.photos_root_row
import kotlin.test.Test
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val CAMERA_NAME = "Camera"
private const val CAMERA_PATH = "DCIM/Camera"
private const val MOVIES_NAME = "Movies"

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-port")
internal class FolderRowTest {
    @Test
    fun folderRow_isCheckbox() {
        runComposeUiTest {
            setFolderRow(folder = cameraFolder)

            onNodeWithText(CAMERA_NAME)
                .assert(
                    SemanticsMatcher.expectValue(
                        key = SemanticsProperties.Role,
                        expectedValue = Role.Checkbox,
                    ),
                )
        }
    }

    @Test
    fun folderRow_photos_saysHowManyItemsAndTheirSize() {
        runComposeUiTest {
            val size = getString(Res.string.label_size_gigabytes, "19.2")

            setFolderRow(folder = cameraFolder)

            onNodeWithText(CAMERA_NAME)
                .assert(hasText(getString(Res.string.media_folder_meta_other, "6,120", size)))
        }
    }

    @Test
    fun folderRow_onePhoto_saysItemInSingular() {
        runComposeUiTest {
            val size = getString(Res.string.label_size_gigabytes, "19.2")

            setFolderRow(folder = cameraFolder.copy(itemCount = 1))

            onNodeWithText(CAMERA_NAME)
                .assert(hasText(getString(Res.string.media_folder_meta_one, "1", size)))
        }
    }

    @Test
    fun folderRow_files_saysHowManyFilesAndTheirSize() {
        runComposeUiTest {
            val size = getString(Res.string.label_size_megabytes, "700")

            setFolderRow(
                folder = moviesFolder,
                category = FolderCategory.FILES,
            )

            onNodeWithText(MOVIES_NAME)
                .assert(hasText(getString(Res.string.files_folder_meta_other, "14", size)))
        }
    }

    @Test
    fun folderRow_oneFile_saysFileInSingular() {
        runComposeUiTest {
            val size = getString(Res.string.label_size_megabytes, "700")

            setFolderRow(
                folder = moviesFolder.copy(itemCount = 1),
                category = FolderCategory.FILES,
            )

            onNodeWithText(MOVIES_NAME)
                .assert(hasText(getString(Res.string.files_folder_meta_one, "1", size)))
        }
    }

    @Test
    fun folderRow_repeatedName_showsPath() {
        runComposeUiTest {
            setFolderRow(folder = cameraFolder.copy(hasRepeatedName = true))

            onNodeWithText(CAMERA_NAME).assert(hasText(CAMERA_PATH))
        }
    }

    @Test
    fun folderRow_uniqueName_hidesPath() {
        runComposeUiTest {
            setFolderRow(folder = cameraFolder)

            onNodeWithText(CAMERA_PATH).assertDoesNotExist()
        }
    }

    @Test
    fun rowOutsideFolders_photos_saysNotInFolder() {
        runComposeUiTest {
            setFolderRow(
                folder = filesOutsideFolders,
                category = FolderCategory.PHOTOS,
            )

            onNodeWithText(getString(Res.string.photos_root_row)).assertIsDisplayed()
        }
    }

    @Test
    fun rowOutsideFolders_files_saysNotInFolder() {
        runComposeUiTest {
            setFolderRow(
                folder = filesOutsideFolders,
                category = FolderCategory.FILES,
            )

            onNodeWithText(getString(Res.string.files_root_row)).assertIsDisplayed()
        }
    }

    @Test
    fun folderRow_checked_isOn() {
        runComposeUiTest {
            setFolderRow(folder = cameraFolder.copy(checked = true))

            onNodeWithText(CAMERA_NAME).assertIsOn()
        }
    }

    @Test
    fun folderRow_unchecked_isOff() {
        runComposeUiTest {
            setFolderRow(folder = cameraFolder.copy(checked = false))

            onNodeWithText(CAMERA_NAME).assertIsOff()
        }
    }
}

private fun ComposeUiTest.setFolderRow(
    folder: FolderUiModel,
    category: FolderCategory = FolderCategory.PHOTOS,
) {
    setContent {
        DeviceTheme {
            FolderRow(
                category = category,
                folder = folder,
                onCheckedChange = {},
            )
        }
    }
}
