package app.grapheneos.backup.ui.choose.folders.screen

import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import app.grapheneos.backup.ui.choose.folders.cameraFolder
import app.grapheneos.backup.ui.choose.folders.filesOutsideFolders
import app.grapheneos.backup.ui.choose.folders.moviesFolder
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.photos_root_row
import app.grapheneos.backup.ui.resources.select_all
import app.grapheneos.backup.ui.testutil.hasToggleableState
import io.mockk.verify
import kotlin.test.Test
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val MOVIES_NAME = "Movies"

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-port")
internal class FoldersScreenSelectionTest {
    @Test
    fun folderRow_clickWhileOff_turnsFolderOn() {
        runComposeUiTest {
            val screenModel = createFoldersScreenModel(
                initialUiState = countedFolders(cameraFolder, moviesFolder),
            )

            setFoldersScreen(screenModel = screenModel)
            onNodeWithText(MOVIES_NAME).performClick()

            runOnIdle {
                verify(exactly = 1) {
                    screenModel.onFolderCheckedChange(
                        path = moviesFolder.path,
                        checked = true,
                    )
                }
            }
        }
    }

    @Test
    fun rowOutsideFolders_click_passesNoPath() {
        runComposeUiTest {
            val screenModel = createFoldersScreenModel(
                initialUiState = countedFolders(filesOutsideFolders),
            )

            setFoldersScreen(screenModel = screenModel)
            onNodeWithText(getString(Res.string.photos_root_row)).performClick()

            runOnIdle {
                verify(exactly = 1) {
                    screenModel.onFolderCheckedChange(
                        path = null,
                        checked = false,
                    )
                }
            }
        }
    }

    @Test
    fun selectAll_oneOfTwoFoldersSelected_isPartlyOn() {
        runComposeUiTest {
            val screenModel = createFoldersScreenModel(
                initialUiState = countedFolders(cameraFolder, moviesFolder),
            )

            setFoldersScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.select_all, "2"))
                .assert(hasToggleableState(state = ToggleableState.Indeterminate))
        }
    }

    @Test
    fun selectAll_oneOfTwoFoldersSelected_saysSizeOfBoth() {
        runComposeUiTest {
            val screenModel = createFoldersScreenModel(
                initialUiState = countedFolders(cameraFolder, moviesFolder),
            )

            val totalBytes = cameraFolder.sizeBytes + moviesFolder.sizeBytes

            setFoldersScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.select_all, "2"))
                .assert(hasText(gigabytesText(bytes = totalBytes)))
        }
    }

    @Test
    fun selectAll_click_callsOnSelectAllClick() {
        runComposeUiTest {
            val screenModel = createFoldersScreenModel(
                initialUiState = countedFolders(cameraFolder, moviesFolder),
            )

            setFoldersScreen(screenModel = screenModel)
            onNodeWithText(getString(Res.string.select_all, "2")).performClick()

            runOnIdle {
                verify(exactly = 1) { screenModel.onSelectAllClick() }
            }
        }
    }

    @Test
    fun selectAll_onlyFolder_isHidden() {
        runComposeUiTest {
            val screenModel = createFoldersScreenModel(
                initialUiState = countedFolders(cameraFolder),
            )

            setFoldersScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.select_all, "1")).assertDoesNotExist()
        }
    }
}
