package app.grapheneos.backup.ui.choose.folders.screen

import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import app.grapheneos.backup.source.d2d.data.model.FolderPath
import app.grapheneos.backup.ui.choose.data.model.FolderCategory
import app.grapheneos.backup.ui.choose.folders.cameraFolder
import app.grapheneos.backup.ui.choose.folders.moviesFolder
import app.grapheneos.backup.ui.navigation.WindowLayout
import app.grapheneos.backup.ui.navigation.shortCompactLayout
import app.grapheneos.backup.ui.navigation.shortExpandedLayout
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.cat_files
import app.grapheneos.backup.ui.resources.select_all
import app.grapheneos.backup.ui.testutil.assertUnclipped
import app.grapheneos.backup.ui.testutil.textLayoutResult
import app.grapheneos.backup.ui.testutil.textLines
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val LONG_NAME = "Screenshots"
private const val LONG_PATH = "Android/media/com.whatsapp/WhatsApp/Media/WhatsApp Images"

// Text keeps its real size only with native graphics.
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
internal class FoldersScreenLargeTextTest {
    @Test
    @Config(qualifiers = "w256dp-h276dp-port-xhdpi", fontScale = 2f)
    fun title_narrowShortWindowLargeText_staysInView() {
        assertTitleStaysInView(layout = shortCompactLayout)
    }

    @Test
    @Config(qualifiers = "w320dp-h248dp-land-xhdpi", fontScale = 2f)
    fun title_smallShortWindowLargeText_staysInView() {
        assertTitleStaysInView(layout = shortCompactLayout)
    }

    @Test
    @Config(qualifiers = "w568dp-h252dp-land-xhdpi", fontScale = 2f)
    fun title_wideShortWindowLargeText_staysInView() {
        assertTitleStaysInView(layout = shortCompactLayout)
    }

    @Test
    @Config(qualifiers = "w880dp-h412dp-land-xhdpi", fontScale = 2f)
    fun title_phoneLandscapeLargeText_staysInView() {
        assertTitleStaysInView(layout = shortExpandedLayout)
    }

    @Test
    @Config(qualifiers = "w256dp-h276dp-port-xhdpi", fontScale = 2f)
    fun selectAll_narrowShortWindowLargeText_staysInView() {
        assertSelectAllStaysInView(layout = shortCompactLayout)
    }

    @Test
    @Config(qualifiers = "w320dp-h248dp-land-xhdpi", fontScale = 2f)
    fun selectAll_smallShortWindowLargeText_staysInView() {
        assertSelectAllStaysInView(layout = shortCompactLayout)
    }

    @Test
    @Config(qualifiers = "w568dp-h252dp-land-xhdpi", fontScale = 2f)
    fun selectAll_wideShortWindowLargeText_staysInView() {
        assertSelectAllStaysInView(layout = shortCompactLayout)
    }

    @Test
    @Config(qualifiers = "w880dp-h412dp-land-xhdpi", fontScale = 2f)
    fun selectAll_phoneLandscapeLargeText_staysInView() {
        assertSelectAllStaysInView(layout = shortExpandedLayout)
    }

    @Test
    @Config(qualifiers = "w256dp-h568dp-port-xhdpi", fontScale = 2f)
    fun folderName_narrowWindowLargeText_staysOnOneLine() {
        runComposeUiTest {
            val folder = cameraFolder.copy(path = FolderPath(value = "Pictures/$LONG_NAME"))
            val screenModel = createFoldersScreenModel(initialUiState = countedFolders(folder))

            setFoldersScreen(screenModel = screenModel)

            assertEquals(
                expected = listOf(LONG_NAME),
                actual = textLines(text = LONG_NAME),
            )
        }
    }

    @Test
    @Config(qualifiers = "w256dp-h568dp-port-xhdpi", fontScale = 2f)
    fun folderPath_narrowWindowLargeText_isNotCutOff() {
        runComposeUiTest {
            val folder = cameraFolder.copy(
                path = FolderPath(value = LONG_PATH),
                hasRepeatedName = true,
            )
            val screenModel = createFoldersScreenModel(initialUiState = countedFolders(folder))

            setFoldersScreen(screenModel = screenModel)

            assertFalse(actual = textLayoutResult(text = LONG_PATH).hasVisualOverflow)
        }
    }

    @Test
    @Config(qualifiers = "w256dp-h568dp-port-xhdpi", fontScale = 2f)
    fun selectAll_narrowWindowLargeText_staysOnOneLine() {
        runComposeUiTest {
            val screenModel = createFoldersScreenModel(
                initialUiState = countedFolders(cameraFolder, moviesFolder),
            )
            val selectAll = getString(Res.string.select_all, "2")

            setFoldersScreen(screenModel = screenModel)

            assertEquals(
                expected = listOf(selectAll),
                actual = textLines(text = selectAll),
            )
        }
    }
}

private fun assertTitleStaysInView(layout: WindowLayout) {
    runComposeUiTest {
        setFoldersScreen(
            screenModel = createFoldersScreenModel(
                initialUiState = countedFolders(cameraFolder, moviesFolder),
            ),
            // Its title is the longer of the two categories.
            category = FolderCategory.FILES,
            layout = layout,
        )

        assertUnclipped(node = onNodeWithText(getString(Res.string.cat_files)))
    }
}

private fun assertSelectAllStaysInView(layout: WindowLayout) {
    runComposeUiTest {
        val selectAll = getString(Res.string.select_all, "2")

        setFoldersScreen(
            screenModel = createFoldersScreenModel(
                initialUiState = countedFolders(cameraFolder, moviesFolder),
            ),
            layout = layout,
        )

        // Only the label: the row's lower padding may continue below the smallest window.
        assertUnclipped(node = onNodeWithText(text = selectAll, useUnmergedTree = true))
    }
}
