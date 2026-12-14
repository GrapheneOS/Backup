package app.grapheneos.backup.ui.connect.screen

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.navigation.compactLayout
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.action_close
import app.grapheneos.backup.ui.resources.connect_action_allow_again
import app.grapheneos.backup.ui.resources.connect_confirm_title
import app.grapheneos.backup.ui.resources.connect_permission_title
import app.grapheneos.backup.ui.resources.connect_picture_confirm
import app.grapheneos.backup.ui.resources.connect_picture_permission
import app.grapheneos.backup.ui.resources.p_access_check_cable
import app.grapheneos.backup.ui.resources.p_access_title
import io.mockk.verify
import kotlin.test.Test
import kotlin.test.assertTrue
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w1280dp-h800dp-land")
internal class ConnectScreenPermissionTest {
    @Test
    fun title_permission_showsPermissionTitle() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = firstPhoneConfirmRequest)

            setConnectScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.connect_permission_title)).assertIsDisplayed()
        }
    }

    @Test
    fun title_permissionDeclined_showsNoAccessTitle() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = declined)

            setConnectScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.p_access_title)).assertIsDisplayed()
        }
    }

    @Test
    fun closeButton_permissionDeclined_callsOnCloseClick() {
        var closed = false

        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = declined)

            setConnectScreen(
                screenModel = screenModel,
                onCloseClick = { closed = true },
            )

            onNodeWithText(getString(Res.string.action_close)).performClick()

            runOnIdle {
                assertTrue(actual = closed)
            }
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h880dp-port")
    fun declinedActions_onPhone_stayInsideWindow() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = declined)

            setConnectScreen(
                screenModel = screenModel,
                layout = compactLayout,
            )

            val close = onNodeWithText(getString(Res.string.action_close))
                .getUnclippedBoundsInRoot()
            val allowAgain = onNodeWithText(getString(Res.string.connect_action_allow_again))
                .getUnclippedBoundsInRoot()
            val windowRight = onRoot().getUnclippedBoundsInRoot().right

            assertTrue(actual = close.left >= 24.dp)
            assertTrue(actual = allowAgain.right <= windowRight - 24.dp)
        }
    }

    @Test
    fun picture_permission_namesThisDevice() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = firstPhoneConfirmRequest)

            setConnectScreen(screenModel = screenModel)

            onNodeWithContentDescription(getString(Res.string.connect_picture_permission))
                .assertIsDisplayed()
        }
    }

    @Test
    fun closeButton_permission_isAbsent() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = firstPhoneConfirmRequest)

            setConnectScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.action_close)).assertDoesNotExist()
        }
    }

    @Test
    fun checkCableButton_permissionDeclined_callsOnCheckCableClick() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = declined)

            setConnectScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.p_access_check_cable)).performClick()

            runOnIdle {
                verify(exactly = 1) { screenModel.onCheckCableClick() }
            }
        }
    }

    @Test
    fun allowAgainButton_permissionDeclined_callsOnAllowAgainClick() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = declined)

            setConnectScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.connect_action_allow_again)).performClick()

            runOnIdle {
                verify(exactly = 1) { screenModel.onAllowAgainClick() }
            }
        }
    }

    @Test
    fun allowAgainButton_accessAgain_callsOnAllowAgainClick() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = accessAgain)

            setConnectScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.connect_action_allow_again)).performClick()

            runOnIdle {
                verify(exactly = 1) { screenModel.onAllowAgainClick() }
            }
        }
    }

    @Test
    fun title_confirm_showsConfirmTitle() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = confirming)

            setConnectScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.connect_confirm_title)).assertIsDisplayed()
        }
    }

    @Test
    fun picture_confirm_saysOtherPhoneNeedsConfirmation() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = confirming)

            setConnectScreen(screenModel = screenModel)

            onNodeWithContentDescription(getString(Res.string.connect_picture_confirm))
                .assertIsDisplayed()
        }
    }
}
