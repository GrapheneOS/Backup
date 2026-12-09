package app.grapheneos.backup.ui.choose.screen

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.action_try_again
import app.grapheneos.backup.ui.resources.choose_action_start
import app.grapheneos.backup.ui.resources.p_inventory_body
import app.grapheneos.backup.ui.resources.p_inventory_title
import io.mockk.verify
import kotlin.test.Test
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-port")
internal class ChooseScreenInventoryFailedTest {
    @Test
    fun heading_inventoryFailed_namesTheProblem() {
        runComposeUiTest {
            setChooseScreen(screenModel = createChooseScreenModel(initialUiState = inventoryFailed))

            onNode(isHeading() and hasText(getString(Res.string.p_inventory_title)))
                .assertIsDisplayed()
        }
    }

    @Test
    fun body_inventoryFailed_saysWhatToDo() {
        runComposeUiTest {
            setChooseScreen(screenModel = createChooseScreenModel(initialUiState = inventoryFailed))

            onNodeWithText(getString(Res.string.p_inventory_body)).assertIsDisplayed()
        }
    }

    @Test
    fun pane_inventoryFailed_isAnnouncedByItsTitle() {
        runComposeUiTest {
            setChooseScreen(screenModel = createChooseScreenModel(initialUiState = inventoryFailed))

            onNode(
                SemanticsMatcher.expectValue(
                    key = SemanticsProperties.PaneTitle,
                    expectedValue = getString(Res.string.p_inventory_title),
                ),
            ).assertExists()
        }
    }

    @Test
    fun startButton_inventoryFailed_isAbsent() {
        runComposeUiTest {
            setChooseScreen(screenModel = createChooseScreenModel(initialUiState = inventoryFailed))

            onNodeWithText(getString(Res.string.choose_action_start)).assertDoesNotExist()
        }
    }

    @Test
    fun tryAgainButton_click_callsOnTryAgainClick() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(initialUiState = inventoryFailed)

            setChooseScreen(screenModel = screenModel)
            onNodeWithText(getString(Res.string.action_try_again)).performClick()

            runOnIdle {
                verify(exactly = 1) { screenModel.onTryAgainClick() }
            }
        }
    }
}
