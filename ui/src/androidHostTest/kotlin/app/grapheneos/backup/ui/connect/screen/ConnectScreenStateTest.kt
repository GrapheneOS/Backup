package app.grapheneos.backup.ui.connect.screen

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import app.grapheneos.backup.ui.connect.screen.model.ConnectUiState
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.connect_again_body_device
import app.grapheneos.backup.ui.resources.connect_again_title
import app.grapheneos.backup.ui.resources.connect_choose_body_other
import app.grapheneos.backup.ui.resources.connect_choose_unnamed
import app.grapheneos.backup.ui.resources.connect_confirm_status
import app.grapheneos.backup.ui.resources.connect_notfound_cable
import app.grapheneos.backup.ui.resources.connect_notfound_cable_sub
import app.grapheneos.backup.ui.resources.connect_notfound_port
import app.grapheneos.backup.ui.resources.connect_notfound_title
import app.grapheneos.backup.ui.resources.connect_notfound_unlock
import app.grapheneos.backup.ui.resources.connect_reading_hint
import app.grapheneos.backup.ui.resources.connect_status_searching
import app.grapheneos.backup.ui.resources.connect_step_cable_device
import app.grapheneos.backup.ui.resources.connect_step_unlock_device
import app.grapheneos.backup.ui.resources.p_access_body
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w1280dp-h800dp-land")
internal class ConnectScreenStateTest {
    @Test
    fun body_choose_countsPhones() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = choosing)
            val phoneCount = choosing.phones.size

            setConnectScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.connect_choose_body_other, phoneCount))
                .assertIsDisplayed()
        }
    }

    @Test
    fun phoneOption_phoneWithoutName_saysUnknownDevice() {
        runComposeUiTest {
            val unnamedPhone = secondPhone.copy(name = null)
            val screenModel = createConnectScreenModel(
                initialUiState = choosing.copy(phones = persistentListOf(firstPhone, unnamedPhone)),
            )

            setConnectScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.connect_choose_unnamed)).assertIsDisplayed()
        }
    }

    @Test
    fun steps_searching_showCableAndUnlock() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = ConnectUiState.Searching)

            setConnectScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.connect_step_cable_device)).assertIsDisplayed()
            onNodeWithText(getString(Res.string.connect_step_unlock_device)).assertIsDisplayed()
        }
    }

    @Test
    fun status_searching_showsSearchingStatus() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = ConnectUiState.Searching)

            setConnectScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.connect_status_searching)).assertIsDisplayed()
        }
    }

    @Test
    fun title_phoneNotFound_showsNotFoundTitle() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = ConnectUiState.NotFound)

            setConnectScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.connect_notfound_title)).assertIsDisplayed()
        }
    }

    @Test
    fun checklist_phoneNotFound_showsEachCheck() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = ConnectUiState.NotFound)

            setConnectScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.connect_notfound_cable)).assertIsDisplayed()
            onNodeWithText(getString(Res.string.connect_notfound_cable_sub)).assertIsDisplayed()
            onNodeWithText(getString(Res.string.connect_notfound_unlock)).assertIsDisplayed()
            onNodeWithText(getString(Res.string.connect_notfound_port)).assertIsDisplayed()
        }
    }

    @Test
    fun title_accessAgain_showsReconnectedTitle() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = accessAgain)

            setConnectScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.connect_again_title)).assertIsDisplayed()
        }
    }

    @Test
    fun body_accessAgain_showsReconnectedBody() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = accessAgain)

            setConnectScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.connect_again_body_device)).assertIsDisplayed()
        }
    }

    @Test
    fun body_permissionDeclined_showsNoAccessBody() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = declined)

            setConnectScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.p_access_body)).assertIsDisplayed()
        }
    }

    @Test
    fun status_waitingForConfirmation_showsWaitingStatus() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = confirming)

            setConnectScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.connect_confirm_status)).assertIsDisplayed()
        }
    }

    @Test
    fun readingHint_connectedReading_isDisplayed() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = reading)

            setConnectScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.connect_reading_hint)).assertIsDisplayed()
        }
    }
}
