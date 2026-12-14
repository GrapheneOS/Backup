package app.grapheneos.backup.ui.connect.screen

import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import app.grapheneos.backup.ui.connect.screen.model.ConnectUiState
import app.grapheneos.backup.ui.navigation.shortCompactLayout
import app.grapheneos.backup.ui.navigation.shortExpandedLayout
import kotlin.test.Test
import kotlin.test.assertEquals
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

// Text keeps its real size only with native graphics. Robolectric draws no system bars, so each
// window is the app's window less its bars.
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
internal class ConnectScreenLargeTextHeadingTest {
    @Test
    @Config(qualifiers = "w568dp-h252dp-land", fontScale = 2f)
    fun accessAgainHeading_shortTwoPanesLargeText_staysInView() {
        runComposeUiTest {
            setConnectScreen(
                screenModel = createConnectScreenModel(initialUiState = accessAgain),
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
    @Config(qualifiers = "w568dp-h252dp-land", fontScale = 2f)
    fun notFoundHeading_shortTwoPanesLargeText_staysInView() {
        runComposeUiTest {
            setConnectScreen(
                screenModel = createConnectScreenModel(initialUiState = ConnectUiState.NotFound),
                layout = shortExpandedLayout,
            )

            val heading = onNode(isHeading())

            assertEquals(
                expected = heading.getUnclippedBoundsInRoot(),
                actual = heading.getBoundsInRoot(),
            )
        }
    }

    // The small actions leave room for the icon above the heading.
    @Test
    @Config(qualifiers = "w600dp-h280dp-land", fontScale = 2f)
    fun declinedIcon_shortWindowLargeTextSmallActions_isShown() {
        runComposeUiTest {
            setConnectScreen(
                screenModel = createConnectScreenModel(initialUiState = declined),
                layout = shortExpandedLayout,
            )

            onNodeWithTag(DECLINED_ICON_TAG).assertExists()
        }
    }

    // A 600dp window with navigation buttons leaves 520dp beside the cutout and the buttons.
    @Test
    @Config(qualifiers = "w520dp-h276dp-land", fontScale = 2f)
    fun declinedHeading_shortTwoPanesLargeText_staysInView() {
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
    @Config(qualifiers = "w320dp-h248dp-land", fontScale = 2f)
    fun readingHeading_smallWindowLargeText_staysInView() {
        runComposeUiTest {
            setConnectScreen(
                screenModel = createConnectScreenModel(initialUiState = reading),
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
    @Config(qualifiers = "w255dp-h276dp-port-xhdpi", fontScale = 2f)
    fun readingHeading_narrowSmallWindowLargeText_staysInView() {
        runComposeUiTest {
            setConnectScreen(
                screenModel = createConnectScreenModel(initialUiState = reading),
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
    @Config(qualifiers = "w568dp-h252dp-land", fontScale = 2f)
    fun readingHeading_shortExpandedLargeText_staysInView() {
        runComposeUiTest {
            setConnectScreen(
                screenModel = createConnectScreenModel(initialUiState = reading),
                layout = shortExpandedLayout,
            )

            val heading = onNode(isHeading())

            assertEquals(
                expected = heading.getUnclippedBoundsInRoot(),
                actual = heading.getBoundsInRoot(),
            )
        }
    }
}
