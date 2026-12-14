package app.grapheneos.backup.ui.connect.screen

import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import app.grapheneos.backup.ui.navigation.shortCompactLayout
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.action_close
import app.grapheneos.backup.ui.resources.connect_action_allow_again
import app.grapheneos.backup.ui.resources.p_access_check_cable
import io.mockk.verify
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

// Text keeps its real size only with native graphics.
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
internal class ConnectScreenDeclinedNarrowWindowTest {
    @Test
    @Config(qualifiers = "w288dp-h296dp-port-xhdpi", fontScale = 2f)
    fun declinedHeading_narrowSmallWindowLargeText_staysInView() {
        runComposeUiTest {
            setConnectScreen(
                screenModel = createConnectScreenModel(initialUiState = declined),
                layout = shortCompactLayout,
            )

            val heading = onNode(isHeading())

            assertEquals(
                expected = heading.getUnclippedBoundsInRoot(),
                actual = heading.getBoundsInRoot(),
            )
        }
    }

    @Test
    @Config(qualifiers = "w288dp-h296dp-port-xhdpi", fontScale = 2f)
    fun declinedAction_narrowSmallWindowLargeText_staysInView() {
        runComposeUiTest {
            setConnectScreen(
                screenModel = createConnectScreenModel(initialUiState = declined),
                layout = shortCompactLayout,
            )

            val action = onNodeWithText(getString(Res.string.connect_action_allow_again))

            assertEquals(
                expected = action.getUnclippedBoundsInRoot(),
                actual = action.getBoundsInRoot(),
            )
        }
    }

    @Test
    @Config(qualifiers = "w288dp-h296dp-port-xhdpi", fontScale = 2f)
    fun closeButton_narrowSmallWindowLargeText_callsOnCloseClick() {
        var closed = false

        runComposeUiTest {
            setConnectScreen(
                screenModel = createConnectScreenModel(initialUiState = declined),
                layout = shortCompactLayout,
                onCloseClick = { closed = true },
            )

            onNodeWithText(getString(Res.string.action_close))
                .performScrollTo()
                .performClick()

            runOnIdle {
                assertTrue(actual = closed)
            }
        }
    }

    @Test
    @Config(qualifiers = "w288dp-h296dp-port-xhdpi", fontScale = 2f)
    fun checkCableButton_narrowSmallWindowLargeText_callsOnCheckCableClick() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = declined)

            setConnectScreen(
                screenModel = screenModel,
                layout = shortCompactLayout,
            )

            onNodeWithText(getString(Res.string.p_access_check_cable))
                .performScrollTo()
                .performClick()

            runOnIdle {
                verify(exactly = 1) { screenModel.onCheckCableClick() }
            }
        }
    }
}
