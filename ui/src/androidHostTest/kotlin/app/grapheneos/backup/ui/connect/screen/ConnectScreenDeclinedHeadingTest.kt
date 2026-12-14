package app.grapheneos.backup.ui.connect.screen

import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertTopPositionInRootIsEqualTo
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.navigation.compactLayout
import app.grapheneos.backup.ui.navigation.shortCompactLayout
import app.grapheneos.backup.ui.navigation.shortExpandedLayout
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.connect_action_allow_again
import kotlin.test.Test
import kotlin.test.assertEquals
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

// Text keeps its real size only with native graphics. Robolectric draws no system bars, so each
// window is the app's window less its bars.
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
internal class ConnectScreenDeclinedHeadingTest {
    @Test
    @Config(qualifiers = "w600dp-h280dp-land", fontScale = 2f)
    fun declinedHeading_shortWindowLargeText_staysInView() {
        runComposeUiTest {
            setConnectScreen(
                screenModel = createConnectScreenModel(initialUiState = declined),
                layout = shortExpandedLayout,
            )

            val heading = onNode(isHeading())

            assertEquals(
                expected = heading.getUnclippedBoundsInRoot(),
                actual = heading.getBoundsInRoot(),
            )
        }
    }

    @Test
    @Config(qualifiers = "w320dp-h312dp-land", fontScale = 2f)
    fun declinedHeading_smallWindowLargeText_staysInView() {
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
    @Config(qualifiers = "w454dp-h272dp-land", fontScale = 2f)
    fun declinedHeading_shortCompactWindowLargeText_staysInView() {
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
    @Config(qualifiers = "w320dp-h268dp-land", fontScale = 2f)
    fun declinedHeading_splitScreenLargeText_staysInView() {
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
    @Config(qualifiers = "w320dp-h406dp-port", fontScale = 2f)
    fun declinedHeading_compactWindowIconHiddenLargeText_staysInView() {
        runComposeUiTest {
            setConnectScreen(
                screenModel = createConnectScreenModel(initialUiState = declined),
                layout = compactLayout,
            )

            val heading = onNode(isHeading())

            assertEquals(
                expected = heading.getUnclippedBoundsInRoot(),
                actual = heading.getBoundsInRoot(),
            )
        }
    }

    @Test
    @Config(qualifiers = "w320dp-h312dp-land", fontScale = 2f)
    fun declinedAction_smallWindowLargeText_staysInView() {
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
    @Config(qualifiers = "w568dp-h252dp-land", fontScale = 2f)
    fun declinedIcon_shortWindowLargeText_isHidden() {
        runComposeUiTest {
            setConnectScreen(
                screenModel = createConnectScreenModel(initialUiState = declined),
                layout = shortExpandedLayout,
            )

            onNodeWithTag(DECLINED_ICON_TAG).assertDoesNotExist()
        }
    }

    @Test
    @Config(qualifiers = "w880dp-h364dp-land")
    fun declinedIcon_phoneLandscape_isShown() {
        runComposeUiTest {
            setConnectScreen(
                screenModel = createConnectScreenModel(initialUiState = declined),
                layout = shortExpandedLayout,
            )

            onNodeWithTag(DECLINED_ICON_TAG).assertExists()
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h860dp-port")
    fun declinedAction_compactWindow_keepsMediumHeight() {
        runComposeUiTest {
            setConnectScreen(
                screenModel = createConnectScreenModel(initialUiState = declined),
                layout = compactLayout,
            )

            onNode(hasClickAction() and hasText(getString(Res.string.connect_action_allow_again)))
                .assertHeightIsEqualTo(expectedHeight = ButtonDefaults.MediumContainerHeight)
        }
    }

    @Test
    @Config(qualifiers = "w320dp-h312dp-land")
    fun declinedAction_smallWindow_isSmall() {
        runComposeUiTest {
            setConnectScreen(
                screenModel = createConnectScreenModel(initialUiState = declined),
                layout = shortCompactLayout,
            )

            onNode(hasClickAction() and hasText(getString(Res.string.connect_action_allow_again)))
                .assertHeightIsEqualTo(expectedHeight = 48.dp)
        }
    }

    @Test
    @Config(qualifiers = "w360dp-h420dp-port", fontScale = 2f)
    fun declinedHeading_compactWindowIconHiddenLargeText_keepsTopMargin() {
        runComposeUiTest {
            setConnectScreen(
                screenModel = createConnectScreenModel(initialUiState = declined),
                layout = compactLayout,
            )

            onNodeWithTag(DECLINED_ICON_TAG).assertDoesNotExist()
            onNode(isHeading()).assertTopPositionInRootIsEqualTo(expectedTop = 72.dp)
        }
    }
}
