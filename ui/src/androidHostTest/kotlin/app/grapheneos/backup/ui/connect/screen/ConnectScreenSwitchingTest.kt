package app.grapheneos.backup.ui.connect.screen

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.connect_action_allow
import app.grapheneos.backup.ui.resources.connect_confirm_note
import app.grapheneos.backup.ui.resources.connect_confirm_status
import app.grapheneos.backup.ui.resources.connect_permission_title
import app.grapheneos.backup.ui.resources.connect_picture_switching
import kotlin.test.Test
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w1280dp-h800dp-land")
internal class ConnectScreenSwitchingTest {
    @Test
    fun status_switching_showsWaitingStatus() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = switching)

            setConnectScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.connect_confirm_status)).assertIsDisplayed()
        }
    }

    @Test
    fun title_switching_staysThatOfPermission() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = switching)

            setConnectScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.connect_permission_title)).assertIsDisplayed()
        }
    }

    // Copy appears on the other phone only after the switch.
    @Test
    fun copyNote_switching_isAbsent() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = switching)

            setConnectScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.connect_confirm_note)).assertDoesNotExist()
        }
    }

    @Test
    fun picture_switching_saysThatPhoneSwitches() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = switching)

            setConnectScreen(screenModel = screenModel)

            onNodeWithContentDescription(getString(Res.string.connect_picture_switching))
                .assertIsDisplayed()
        }
    }

    // The user has just allowed access, so asking for it again would look like a failure.
    @Test
    fun allowButton_switching_isAbsent() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = switching)

            setConnectScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.connect_action_allow)).assertDoesNotExist()
        }
    }
}
