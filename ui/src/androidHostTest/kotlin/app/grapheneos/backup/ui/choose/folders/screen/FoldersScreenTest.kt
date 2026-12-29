package app.grapheneos.backup.ui.choose.folders.screen

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.v2.runComposeUiTest
import app.grapheneos.backup.source.d2d.data.model.FolderPath
import app.grapheneos.backup.ui.choose.category.screen.model.CategoryEffect
import app.grapheneos.backup.ui.choose.data.model.FolderCategory
import app.grapheneos.backup.ui.choose.folders.cameraFolder
import app.grapheneos.backup.ui.choose.folders.moviesFolder
import app.grapheneos.backup.ui.choose.folders.screen.model.FoldersUiState
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.cat_files
import app.grapheneos.backup.ui.resources.cat_photos
import app.grapheneos.backup.ui.resources.cd_back
import app.grapheneos.backup.ui.resources.files_nothing_found
import app.grapheneos.backup.ui.resources.folders_note
import app.grapheneos.backup.ui.resources.photos_nothing_found
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.flow.flowOf
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-port")
internal class FoldersScreenTest {
    @Test
    fun title_photos_isHeading() {
        runComposeUiTest {
            val screenModel = createFoldersScreenModel(
                initialUiState = countedFolders(cameraFolder, moviesFolder),
            )

            setFoldersScreen(
                screenModel = screenModel,
                category = FolderCategory.PHOTOS,
            )

            onNode(isHeading() and hasText(text = getString(Res.string.cat_photos)))
                .assertIsDisplayed()
        }
    }

    @Test
    fun title_files_isHeading() {
        runComposeUiTest {
            val screenModel = createFoldersScreenModel(
                initialUiState = countedFolders(cameraFolder, moviesFolder),
            )

            setFoldersScreen(
                screenModel = screenModel,
                category = FolderCategory.FILES,
            )

            onNode(isHeading() and hasText(text = getString(Res.string.cat_files)))
                .assertIsDisplayed()
        }
    }

    @Test
    fun lastFolder_longList_scrollsIntoView() {
        runComposeUiTest {
            val folders = List(size = 200) { index ->
                cameraFolder.copy(path = FolderPath(value = "Pictures/Album $index"))
            }
            val screenModel = createFoldersScreenModel(
                initialUiState = FoldersUiState.Counted(folders = folders.toPersistentList()),
            )

            setFoldersScreen(screenModel = screenModel)
            onNode(hasScrollToNodeAction()).performScrollToNode(hasText(text = "Album 199"))

            onNodeWithText("Album 199").assertIsDisplayed()
        }
    }

    @Test
    fun folders_sameName_showsBoth() {
        runComposeUiTest {
            val folder = cameraFolder.copy(hasRepeatedName = true)
            val screenModel = createFoldersScreenModel(
                initialUiState = countedFolders(
                    folder.copy(path = FolderPath(value = "DCIM/Screenshots")),
                    folder.copy(path = FolderPath(value = "Pictures/Screenshots")),
                ),
            )

            setFoldersScreen(screenModel = screenModel)

            onAllNodesWithText("Screenshots").assertCountEquals(expectedSize = 2)
        }
    }

    @Test
    fun note_foldersShown_saysFilesCannotBePicked() {
        runComposeUiTest {
            val screenModel = createFoldersScreenModel(
                initialUiState = countedFolders(cameraFolder, moviesFolder),
            )

            setFoldersScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.folders_note)).assertIsDisplayed()
        }
    }

    @Test
    fun noFolders_photos_saysNothingFound() {
        runComposeUiTest {
            val screenModel = createFoldersScreenModel(
                initialUiState = FoldersUiState.NoFolders,
            )

            setFoldersScreen(
                screenModel = screenModel,
                category = FolderCategory.PHOTOS,
            )

            onNodeWithText(getString(Res.string.photos_nothing_found)).assertIsDisplayed()
        }
    }

    @Test
    fun noFolders_files_saysNothingFound() {
        runComposeUiTest {
            val screenModel = createFoldersScreenModel(
                initialUiState = FoldersUiState.NoFolders,
            )

            setFoldersScreen(
                screenModel = screenModel,
                category = FolderCategory.FILES,
            )

            onNodeWithText(getString(Res.string.files_nothing_found)).assertIsDisplayed()
        }
    }

    @Test
    fun backButton_click_callsOnBackClick() {
        runComposeUiTest {
            val screenModel = createFoldersScreenModel(
                initialUiState = countedFolders(cameraFolder, moviesFolder),
            )
            var backClicked = false

            setFoldersScreen(
                screenModel = screenModel,
                onBackClick = { backClicked = true },
            )
            onNodeWithContentDescription(getString(Res.string.cd_back)).performClick()

            runOnIdle {
                assertTrue(actual = backClicked)
            }
        }
    }

    @Test
    fun phoneDisconnectedEffect_sent_callsOnPhoneDisconnect() {
        runComposeUiTest {
            val screenModel = createFoldersScreenModel(
                initialUiState = countedFolders(cameraFolder, moviesFolder),
                effects = flowOf(CategoryEffect.PhoneDisconnected),
            )
            var disconnected = false

            setFoldersScreen(
                screenModel = screenModel,
                onPhoneDisconnect = { disconnected = true },
            )

            runOnIdle {
                assertTrue(actual = disconnected)
            }
        }
    }

    @Test
    fun inventoryFailedEffect_sent_callsOnInventoryFail() {
        runComposeUiTest {
            val screenModel = createFoldersScreenModel(
                initialUiState = countedFolders(cameraFolder, moviesFolder),
                effects = flowOf(CategoryEffect.InventoryFailed),
            )
            var failed = false

            setFoldersScreen(
                screenModel = screenModel,
                onInventoryFail = { failed = true },
            )

            runOnIdle {
                assertTrue(actual = failed)
            }
        }
    }
}
