package app.grapheneos.backup.ui.connect.screen

import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.connect.screen.model.ConnectUiState
import app.grapheneos.backup.ui.navigation.shortExpandedLayout
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.connect_action_search_again
import app.grapheneos.backup.ui.resources.connect_choose_title
import app.grapheneos.backup.ui.resources.connect_notfound_title
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w880dp-h412dp-land")
internal class ConnectScreenShortWindowTest {
    @Test
    fun heading_shortExpandedLayout_sitsNearTop() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = ConnectUiState.NotFound)

            setConnectScreen(
                screenModel = screenModel,
                layout = shortExpandedLayout,
            )

            val heading = onNodeWithText(getString(Res.string.connect_notfound_title))
                .getUnclippedBoundsInRoot()

            assertTrue(actual = heading.top <= 40.dp)
        }
    }

    @Test
    fun searchAgainButton_shortExpandedLayout_endsAtPaneMargin() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = ConnectUiState.NotFound)

            setConnectScreen(
                screenModel = screenModel,
                layout = shortExpandedLayout,
            )

            val button = onNodeWithText(getString(Res.string.connect_action_search_again))
                .getUnclippedBoundsInRoot()
            val windowBottom = onRoot().getUnclippedBoundsInRoot().bottom

            assertEquals(
                expected = 24f,
                actual = (windowBottom - button.bottom).value,
                absoluteTolerance = 0.5f,
            )
        }
    }

    @Test
    fun heading_shortWindowChoose_sitsAtTop() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = choosing)

            setConnectScreen(
                screenModel = screenModel,
                layout = shortExpandedLayout,
            )

            val heading = onNodeWithText(getString(Res.string.connect_choose_title))
                .getUnclippedBoundsInRoot()

            assertTrue(actual = heading.top <= 16.dp)
        }
    }

    @Test
    fun declinedIcon_wideShortWindow_sitsAtTop() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = declined)

            setConnectScreen(
                screenModel = screenModel,
                layout = shortExpandedLayout,
            )

            val icon = onNodeWithTag(DECLINED_ICON_TAG).getUnclippedBoundsInRoot()

            assertTrue(actual = icon.top <= 16.dp)
        }
    }
}
