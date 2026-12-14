package app.grapheneos.backup.ui.connect.screen

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import app.grapheneos.backup.ui.connect.screen.model.ConnectUiState
import app.grapheneos.backup.ui.navigation.compactLayout
import app.grapheneos.backup.ui.navigation.mediumLayout
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.connect_action_search_again
import app.grapheneos.backup.ui.resources.connect_notfound_title
import app.grapheneos.backup.ui.resources.connect_step_unlock_device
import io.mockk.every
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.MutableStateFlow
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

// Text keeps its real size only with native graphics, which the scroll offsets depend on.
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
internal class ConnectScreenScrollTest {
    @Test
    @Config(qualifiers = "w360dp-h480dp-port")
    fun heading_stepChangesAfterScroll_opensAtTop() {
        runComposeUiTest {
            val uiState = MutableStateFlow<ConnectUiState>(value = ConnectUiState.Searching)
            val screenModel = createConnectScreenModel(initialUiState = ConnectUiState.Searching)
            every { screenModel.uiState } returns uiState
            setConnectScreen(
                screenModel = screenModel,
                layout = compactLayout,
            )

            onNodeWithText(getString(Res.string.connect_step_unlock_device)).performScrollTo()
            uiState.value = ConnectUiState.NotFound

            onNodeWithText(getString(Res.string.connect_notfound_title)).assertIsDisplayed()
        }
    }

    @Test
    @Config(qualifiers = "w640dp-h480dp-land")
    fun searchAgainButton_lowMediumWindow_staysOnScreen() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = ConnectUiState.NotFound)

            setConnectScreen(
                screenModel = screenModel,
                layout = mediumLayout,
            )

            val button = onNodeWithText(getString(Res.string.connect_action_search_again))
                .getUnclippedBoundsInRoot()
            val windowBottom = onRoot().getUnclippedBoundsInRoot().bottom

            assertTrue(actual = button.bottom <= windowBottom)
        }
    }
}
