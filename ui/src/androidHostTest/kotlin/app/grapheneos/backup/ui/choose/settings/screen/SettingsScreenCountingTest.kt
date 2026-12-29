package app.grapheneos.backup.ui.choose.settings.screen

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import app.grapheneos.backup.ui.choose.settings.component.LOADER_DELAY
import app.grapheneos.backup.ui.choose.settings.screen.model.SettingsUiState
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.choose_counting
import app.grapheneos.backup.ui.resources.settings_security_title
import kotlin.test.Test
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-port")
internal class SettingsScreenCountingTest {
    @Test
    fun loader_justOpened_isHidden() {
        runComposeUiTest {
            val screenModel = createSettingsScreenModel(initialUiState = SettingsUiState.Counting)

            setSettingsScreen(screenModel = screenModel)
            waitForIdle()

            onNodeWithText(getString(Res.string.choose_counting)).assertDoesNotExist()
        }
    }

    @Test
    fun loader_stillCountingAfterDelay_isShown() {
        runComposeUiTest {
            val screenModel = createSettingsScreenModel(initialUiState = SettingsUiState.Counting)

            setSettingsScreen(screenModel = screenModel)
            waitForIdle()
            mainClock.advanceTimeBy(milliseconds = LOADER_DELAY.inWholeMilliseconds)

            onNodeWithText(getString(Res.string.choose_counting)).assertIsDisplayed()
        }
    }

    @Test
    fun securityNote_counting_isShown() {
        runComposeUiTest {
            val screenModel = createSettingsScreenModel(initialUiState = SettingsUiState.Counting)

            setSettingsScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.settings_security_title)).assertIsDisplayed()
        }
    }
}
