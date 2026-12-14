package app.grapheneos.backup.ui.connect.screen

import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import app.grapheneos.backup.ui.connect.screen.model.ConnectUiState
import app.grapheneos.backup.ui.navigation.compactLayout
import app.grapheneos.backup.ui.navigation.mediumLayout
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.connect_action_search_again
import kotlin.test.Test
import kotlin.test.assertTrue
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
internal class ConnectScreenWidthTest {
    @Test
    @Config(qualifiers = "w412dp-h880dp-port")
    fun searchAgainButton_compactLayout_spansWindow() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = ConnectUiState.NotFound)

            setConnectScreen(
                screenModel = screenModel,
                layout = compactLayout,
            )

            val button = onNodeWithText(getString(Res.string.connect_action_search_again))
                .getUnclippedBoundsInRoot()
            val window = onRoot().getUnclippedBoundsInRoot()

            assertTrue(actual = button.right - button.left > (window.right - window.left) / 2)
        }
    }

    @Test
    @Config(qualifiers = "w800dp-h1280dp-port")
    fun searchAgainButton_mediumLayout_keepsItsWidth() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = ConnectUiState.NotFound)

            setConnectScreen(
                screenModel = screenModel,
                layout = mediumLayout,
            )

            val button = onNodeWithText(getString(Res.string.connect_action_search_again))
                .getUnclippedBoundsInRoot()
            val window = onRoot().getUnclippedBoundsInRoot()

            assertTrue(actual = button.right - button.left < (window.right - window.left) / 2)
        }
    }
}
