package app.grapheneos.backup.ui.choose.folders.screen

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import app.grapheneos.backup.ui.choose.folders.cameraFolder
import app.grapheneos.backup.ui.choose.folders.moviesFolder
import app.grapheneos.backup.ui.navigation.WindowLayout
import app.grapheneos.backup.ui.navigation.compactLayout
import app.grapheneos.backup.ui.navigation.shortCompactLayout
import app.grapheneos.backup.ui.navigation.shortExpandedLayout
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.cd_back
import app.grapheneos.backup.ui.resources.detail_selected_folders_one
import app.grapheneos.backup.ui.resources.detail_selected_folders_other
import kotlin.test.Test
import kotlin.test.assertTrue
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-port")
internal class FoldersScreenSubtitleTest {
    @Test
    fun subtitle_oneOfTwoFoldersSelected_saysHowManyAndTheirSize() {
        runComposeUiTest {
            showOneOfTwoFoldersSelected(layout = compactLayout)

            onNodeWithText(oneOfTwoFoldersText()).assertIsDisplayed()
        }
    }

    @Test
    fun subtitle_onlyFolder_saysFolderInSingular() {
        runComposeUiTest {
            val screenModel = createFoldersScreenModel(
                initialUiState = countedFolders(cameraFolder),
            )
            val size = gigabytesText(bytes = cameraFolder.sizeBytes)

            setFoldersScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.detail_selected_folders_one, "1", "1", size))
                .assertIsDisplayed()
        }
    }

    @Test
    fun subtitle_tallWindow_isInTopBar() {
        runComposeUiTest {
            showOneOfTwoFoldersSelected(layout = compactLayout)

            assertTrue(actual = subtitleTop() < backButtonBottom())
        }
    }

    @Test
    @Config(qualifiers = "w880dp-h412dp-land")
    fun subtitle_wideShortWindow_isInTopBar() {
        runComposeUiTest {
            showOneOfTwoFoldersSelected(layout = shortExpandedLayout)

            assertTrue(actual = subtitleTop() < backButtonBottom())
        }
    }

    @Test
    @Config(qualifiers = "w320dp-h400dp-port")
    fun subtitle_narrowShortWindow_isBelowTopBar() {
        runComposeUiTest {
            showOneOfTwoFoldersSelected(layout = shortCompactLayout)

            assertTrue(actual = subtitleTop() >= backButtonBottom())
        }
    }
}

private fun ComposeUiTest.showOneOfTwoFoldersSelected(layout: WindowLayout) {
    setFoldersScreen(
        screenModel = createFoldersScreenModel(
            initialUiState = countedFolders(cameraFolder, moviesFolder),
        ),
        layout = layout,
    )
}

private suspend fun ComposeUiTest.subtitleTop(): Dp {
    return onNodeWithText(oneOfTwoFoldersText()).getUnclippedBoundsInRoot().top
}

private suspend fun ComposeUiTest.backButtonBottom(): Dp {
    return onNodeWithContentDescription(getString(Res.string.cd_back))
        .getUnclippedBoundsInRoot()
        .bottom
}

private suspend fun oneOfTwoFoldersText(): String {
    val size = gigabytesText(bytes = cameraFolder.sizeBytes)

    return getString(Res.string.detail_selected_folders_other, "1", "2", size)
}
