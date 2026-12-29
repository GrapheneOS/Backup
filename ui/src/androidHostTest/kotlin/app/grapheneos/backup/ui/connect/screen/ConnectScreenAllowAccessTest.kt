package app.grapheneos.backup.ui.connect.screen

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import app.grapheneos.backup.ui.navigation.WindowLayout
import app.grapheneos.backup.ui.navigation.shortCompactLayout
import app.grapheneos.backup.ui.navigation.shortExpandedLayout
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.connect_action_allow
import io.mockk.verify
import kotlin.test.Test
import kotlin.test.assertEquals
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

// Text keeps its real size only with native graphics. Robolectric draws no system bars, so each
// small window is the app's window less its bars.
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
internal class ConnectScreenAllowAccessTest {
    @Test
    @Config(qualifiers = "w1280dp-h800dp-land")
    fun allowButton_permission_callsOnAllowAgainClick() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = firstPhoneConfirmRequest)

            setConnectScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.connect_action_allow)).performClick()

            runOnIdle {
                verify(exactly = 1) { screenModel.onAllowAgainClick() }
            }
        }
    }

    @Test
    @Config(qualifiers = "w255dp-h228dp-land-xhdpi", fontScale = 2f)
    fun permissionHeading_narrowSmallWindowLargeText_staysInView() {
        runComposeUiTest {
            assertHeadingStaysInView(layout = shortCompactLayout)
        }
    }

    @Test
    @Config(qualifiers = "w320dp-h200dp-land-xhdpi", fontScale = 2f)
    fun permissionHeading_smallWindowLargeText_staysInView() {
        runComposeUiTest {
            assertHeadingStaysInView(layout = shortCompactLayout)
        }
    }

    @Test
    @Config(qualifiers = "w568dp-h252dp-land", fontScale = 2f)
    fun permissionHeading_shortTwoPanesLargeText_staysInView() {
        runComposeUiTest {
            assertHeadingStaysInView(layout = shortExpandedLayout)
        }
    }

    @Test
    @Config(qualifiers = "w255dp-h228dp-land-xhdpi", fontScale = 2f)
    fun allowButton_narrowSmallWindowLargeText_staysInView() {
        runComposeUiTest {
            assertAllowButtonStaysInView(layout = shortCompactLayout)
        }
    }

    @Test
    @Config(qualifiers = "w320dp-h200dp-land-xhdpi", fontScale = 2f)
    fun allowButton_smallWindowLargeText_staysInView() {
        runComposeUiTest {
            assertAllowButtonStaysInView(layout = shortCompactLayout)
        }
    }

    @Test
    @Config(qualifiers = "w568dp-h252dp-land", fontScale = 2f)
    fun allowButton_shortTwoPanesLargeText_staysInView() {
        runComposeUiTest {
            assertAllowButtonStaysInView(layout = shortExpandedLayout)
        }
    }

    private fun ComposeUiTest.assertHeadingStaysInView(layout: WindowLayout) {
        setPermissionStep(layout = layout)

        assertStaysInView(node = onNode(isHeading()))
    }

    private suspend fun ComposeUiTest.assertAllowButtonStaysInView(layout: WindowLayout) {
        setPermissionStep(layout = layout)

        assertStaysInView(node = onNodeWithText(getString(Res.string.connect_action_allow)))
    }

    private fun ComposeUiTest.setPermissionStep(layout: WindowLayout) {
        setConnectScreen(
            screenModel = createConnectScreenModel(initialUiState = firstPhoneConfirmRequest),
            layout = layout,
        )
    }
}

private fun assertStaysInView(node: SemanticsNodeInteraction) {
    assertEquals(
        expected = node.getUnclippedBoundsInRoot(),
        actual = node.getBoundsInRoot(),
    )
}
