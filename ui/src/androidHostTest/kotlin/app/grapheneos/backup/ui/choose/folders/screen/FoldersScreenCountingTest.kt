package app.grapheneos.backup.ui.choose.folders.screen

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import app.grapheneos.backup.ui.choose.category.component.LOADER_DELAY
import app.grapheneos.backup.ui.choose.folders.screen.model.FoldersUiState
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.choose_counting
import kotlin.test.Test
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-port")
internal class FoldersScreenCountingTest {
    @Test
    fun loader_justOpened_isHidden() {
        runComposeUiTest {
            val screenModel = createFoldersScreenModel(
                initialUiState = FoldersUiState.Counting,
            )

            setFoldersScreen(screenModel = screenModel)
            waitForIdle()

            onNodeWithText(getString(Res.string.choose_counting)).assertDoesNotExist()
        }
    }

    @Test
    fun loader_stillCountingAfterDelay_isShown() {
        runComposeUiTest {
            val screenModel = createFoldersScreenModel(
                initialUiState = FoldersUiState.Counting,
            )

            setFoldersScreen(screenModel = screenModel)
            waitForIdle()
            mainClock.advanceTimeBy(milliseconds = LOADER_DELAY.inWholeMilliseconds)

            onNodeWithText(getString(Res.string.choose_counting)).assertIsDisplayed()
        }
    }
}
