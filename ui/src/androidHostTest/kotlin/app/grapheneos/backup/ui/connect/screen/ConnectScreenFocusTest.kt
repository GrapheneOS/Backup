package app.grapheneos.backup.ui.connect.screen

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ComposeUiTestConfig
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.connect.screen.model.ConnectUiState
import app.grapheneos.backup.ui.navigation.compactLayout
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.action_close
import app.grapheneos.backup.ui.resources.action_continue
import app.grapheneos.backup.ui.resources.p_access_check_cable
import io.mockk.every
import io.mockk.verify
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertNotEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.MutableStateFlow
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h880dp-port")
internal class ConnectScreenFocusTest {
    @Test
    fun phoneOption_phoneJoinsAboveFocused_enterChoosesFocusedPhone() {
        runComposeUiTest(
            config = ComposeUiTestConfig(inputMode = InputMode.Keyboard),
        ) {
            val uiState = MutableStateFlow<ConnectUiState>(value = choosing)
            val screenModel = createConnectScreenModel(initialUiState = choosing)
            every { screenModel.uiState } returns uiState

            setConnectScreen(
                screenModel = screenModel,
                layout = compactLayout,
            )
            onNodeWithText(secondPhone.name!!).requestFocus()

            uiState.value =
                choosing.copy(phones = persistentListOf(firstPhone, thirdPhone, secondPhone))
            onRoot().performKeyInput { pressKey(Key.Enter) }

            verify(exactly = 1) { screenModel.onPhoneClick(secondPhone) }
        }
    }

    @Test
    fun phoneOption_keyboardFocus_drawsFocusRing() {
        runComposeUiTest(
            config = ComposeUiTestConfig(inputMode = InputMode.Keyboard),
        ) {
            setConnectScreen(
                screenModel = createConnectScreenModel(initialUiState = choosing),
                layout = compactLayout,
            )
            val phone = onNodeWithText(secondPhone.name!!)

            onNodeWithText(firstPhone.name!!).requestFocus()
            val unfocusedPixel = focusRingPixel(node = phone)

            phone.requestFocus()

            assertNotEquals(illegal = unfocusedPixel, actual = focusRingPixel(node = phone))
        }
    }

    @Test
    fun phoneOption_keyboardFocus_drawsFocusRingOverNextOption() {
        runComposeUiTest(
            config = ComposeUiTestConfig(inputMode = InputMode.Keyboard),
        ) {
            setConnectScreen(
                screenModel = createConnectScreenModel(initialUiState = choosing),
                layout = compactLayout,
            )
            val phone = onNodeWithText(firstPhone.name!!)
            val bounds = phone.fetchSemanticsNode().boundsInRoot
            // Inside the next option, under the ring that runs 3.5dp below this one.
            val y = with(density) { floor(bounds.bottom + 3.5.dp.toPx()).toInt() }
            val x = bounds.center.x.roundToInt()

            onNodeWithText(getString(Res.string.action_continue)).requestFocus()
            val unfocusedPixel = onRoot().captureToImage().toPixelMap()[x, y]

            phone.requestFocus()

            assertNotEquals(
                illegal = unfocusedPixel,
                actual = onRoot().captureToImage().toPixelMap()[x, y],
            )
        }
    }

    @Test
    fun declinedClose_keyboardFocus_drawsFocusRing() {
        runComposeUiTest(
            config = ComposeUiTestConfig(inputMode = InputMode.Keyboard),
        ) {
            setConnectScreen(
                screenModel = createConnectScreenModel(initialUiState = declined),
                layout = compactLayout,
            )
            val close = onNodeWithText(getString(Res.string.action_close))

            onNodeWithText(getString(Res.string.p_access_check_cable)).requestFocus()
            val unfocusedPixel = focusRingPixel(node = close)

            close.requestFocus()

            assertNotEquals(illegal = unfocusedPixel, actual = focusRingPixel(node = close))
        }
    }
}

// The pixel under the middle of the focus ring, which runs 3.5dp outside the node's left edge.
private fun ComposeUiTest.focusRingPixel(node: SemanticsNodeInteraction): Color {
    val bounds = node.fetchSemanticsNode().boundsInRoot
    val x = with(density) { floor(bounds.left - 3.5.dp.toPx()).toInt() }

    return onRoot().captureToImage().toPixelMap()[x, bounds.center.y.roundToInt()]
}
