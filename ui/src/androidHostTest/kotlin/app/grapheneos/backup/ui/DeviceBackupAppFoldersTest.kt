package app.grapheneos.backup.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import app.grapheneos.backup.source.d2d.data.model.CategoryInventory
import app.grapheneos.backup.source.d2d.data.model.InventoryReadException
import app.grapheneos.backup.source.d2d.data.model.PhoneDisconnectedException
import app.grapheneos.backup.ui.choose.data.cameraPath
import app.grapheneos.backup.ui.choose.data.filesInventory
import app.grapheneos.backup.ui.choose.data.onlyCameraInventory
import app.grapheneos.backup.ui.choose.data.photosInventory
import app.grapheneos.backup.ui.choose.data.screenshotsPath
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.cat_files
import app.grapheneos.backup.ui.resources.cat_photos
import app.grapheneos.backup.ui.resources.cd_back
import app.grapheneos.backup.ui.resources.choose_count_folders_partial
import app.grapheneos.backup.ui.resources.connect_title
import app.grapheneos.backup.ui.resources.files_root_row
import app.grapheneos.backup.ui.resources.label_size_kilobytes
import app.grapheneos.backup.ui.resources.p_inventory_title
import kotlin.test.Test
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.receiveAsFlow
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private const val BYTES_PER_KILOBYTE = 1_000L

@RunWith(RobolectricTestRunner::class)
internal class DeviceBackupAppFoldersTest {
    @Test
    fun deviceBackupApp_photosClicked_opensPhotoFolders() {
        val application = createApplication(
            connectionAttempts = listOf(acceptedPhoneEvents()),
            inventory = flowOf(listOf(photosInventory, filesInventory)),
        )

        runComposeUiTest {
            showApp(application = application)
            openCategory(title = Res.string.cat_photos)

            onNodeWithText(text = cameraPath.name).assertIsDisplayed()
        }

        application.close()
    }

    @Test
    fun deviceBackupApp_filesClicked_opensFileFolders() {
        val application = createApplication(
            connectionAttempts = listOf(acceptedPhoneEvents()),
            inventory = flowOf(listOf(photosInventory, filesInventory)),
        )

        runComposeUiTest {
            showApp(application = application)
            openCategory(title = Res.string.cat_files)

            onNodeWithText(text = getString(Res.string.files_root_row)).assertIsDisplayed()
        }

        application.close()
    }

    @Test
    fun deviceBackupApp_phoneDisconnectsOnFolders_searchesAgain() {
        val inventory = Channel<List<CategoryInventory>>()
        val application = createApplication(
            connectionAttempts = listOf(acceptedPhoneEvents(), noPhoneEvents()),
            inventory = inventory.receiveAsFlow(),
        )

        runComposeUiTest {
            showApp(application = application)
            openCategory(title = Res.string.cat_photos)

            inventory.close(cause = PhoneDisconnectedException())
            waitForIdle()

            onNode(isHeading() and hasText(text = getString(Res.string.connect_title)))
                .assertIsDisplayed()
        }

        application.close()
    }

    @Test
    fun deviceBackupApp_inventoryFailsOnFolders_showsChooseProblem() {
        val inventory = Channel<List<CategoryInventory>>()
        val application = createApplication(
            // A second search would find no phone, so opening Connect by mistake fails the test.
            connectionAttempts = listOf(acceptedPhoneEvents(), noPhoneEvents()),
            inventory = inventory.receiveAsFlow(),
        )

        runComposeUiTest {
            showApp(application = application)
            openCategory(title = Res.string.cat_photos)

            inventory.close(cause = InventoryReadException())
            waitForIdle()

            onNode(isHeading() and hasText(text = getString(Res.string.p_inventory_title)))
                .assertIsDisplayed()
        }

        application.close()
    }

    @Test
    fun deviceBackupApp_folderOffOnFolders_showsPartialChoiceOnChoose() {
        val application = createApplication(
            connectionAttempts = listOf(acceptedPhoneEvents()),
            inventory = flowOf(listOf(photosInventory)),
        )

        runComposeUiTest {
            val photosTitle = getString(Res.string.cat_photos)
            val cameraKilobytes = onlyCameraInventory.sizeBytes / BYTES_PER_KILOBYTE
            val partialChoice = getString(
                Res.string.choose_count_folders_partial,
                onlyCameraInventory.folders.size.toString(),
                photosInventory.folders.size.toString(),
                getString(Res.string.label_size_kilobytes, cameraKilobytes.toString()),
            )

            showApp(application = application)
            openCategory(title = Res.string.cat_photos)
            onNodeWithText(text = screenshotsPath.name).performClick()
            onNodeWithContentDescription(label = getString(Res.string.cd_back)).performClick()
            waitForIdle()

            // The folder screen says the same under its title, but only Choose says both in one row.
            onNode(hasText(text = photosTitle) and hasText(text = partialChoice))
                .performScrollTo()
                .assertIsDisplayed()
        }

        application.close()
    }
}
