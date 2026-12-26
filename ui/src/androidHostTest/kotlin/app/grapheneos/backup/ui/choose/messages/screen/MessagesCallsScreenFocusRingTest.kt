package app.grapheneos.backup.ui.choose.messages.screen

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ComposeUiTestConfig
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.navigation.WindowLayout
import app.grapheneos.backup.ui.navigation.compactLayout
import app.grapheneos.backup.ui.navigation.shortExpandedLayout
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.cd_back
import app.grapheneos.backup.ui.resources.msgs_attachments
import app.grapheneos.backup.ui.resources.msgs_calls
import app.grapheneos.backup.ui.resources.msgs_sms
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertNotEquals
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

// The middle of the ring's 3dp stroke, which starts 2dp outside the element.
private val RingMiddleOutset = 3.5.dp

private enum class RingSide {
    Left,
    Top,
    Bottom,
}

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp-port")
internal class MessagesCallsScreenFocusRingTest {
    @Test
    fun smsRow_keyboardFocus_drawsFocusRing() {
        runFocusRingTest {
            // The text matches the merged node of the whole row.
            val smsRow = onNodeWithText(getString(Res.string.msgs_sms))
            val point = ringPoint(node = smsRow, side = RingSide.Left)

            onNodeWithText(getString(Res.string.msgs_calls)).requestFocus()
            val unfocusedPixel = pixelAt(point = point)

            smsRow.requestFocus()

            assertNotEquals(illegal = unfocusedPixel, actual = pixelAt(point = point))
        }
    }

    @Test
    fun smsRow_keyboardFocus_drawsFocusRingOverAttachmentsRow() {
        runFocusRingTest {
            val smsRow = onNodeWithText(getString(Res.string.msgs_sms))
            // Inside the attachments row, which starts 2dp below the SMS row.
            val point = ringPoint(node = smsRow, side = RingSide.Bottom)

            onNodeWithText(getString(Res.string.msgs_calls)).requestFocus()
            val unfocusedPixel = pixelAt(point = point)

            smsRow.requestFocus()

            assertNotEquals(illegal = unfocusedPixel, actual = pixelAt(point = point))
        }
    }

    @Test
    fun attachmentsRow_keyboardFocus_drawsFocusRing() {
        runFocusRingTest {
            val attachmentsRow = onNodeWithText(getString(Res.string.msgs_attachments))
            val point = ringPoint(node = attachmentsRow, side = RingSide.Left)

            onNodeWithText(getString(Res.string.msgs_calls)).requestFocus()
            val unfocusedPixel = pixelAt(point = point)

            attachmentsRow.requestFocus()

            assertNotEquals(illegal = unfocusedPixel, actual = pixelAt(point = point))
        }
    }

    @Test
    fun backButton_keyboardFocus_drawsFocusRingAroundCircle() {
        runFocusRingTest {
            // The node of the circle, which is smaller than the button's touch area.
            val backButton = onNodeWithContentDescription(getString(Res.string.cd_back))
            val point = ringPoint(node = backButton, side = RingSide.Left)

            onNodeWithText(getString(Res.string.msgs_sms)).requestFocus()
            val unfocusedPixel = pixelAt(point = point)

            backButton.requestFocus()

            assertNotEquals(illegal = unfocusedPixel, actual = pixelAt(point = point))
        }
    }

    @Test
    @Config(qualifiers = "w880dp-h412dp-land")
    fun smsRow_keyboardFocusInShortWindow_drawsFocusRingAboveRow() {
        runFocusRingTest(layout = shortExpandedLayout) {
            val smsRow = onNodeWithText(getString(Res.string.msgs_sms))
            val point = ringPoint(node = smsRow, side = RingSide.Top)

            onNodeWithText(getString(Res.string.msgs_calls)).requestFocus()
            val unfocusedPixel = pixelAt(point = point)

            smsRow.requestFocus()

            assertNotEquals(illegal = unfocusedPixel, actual = pixelAt(point = point))
        }
    }
}

private fun runFocusRingTest(
    layout: WindowLayout = compactLayout,
    block: suspend ComposeUiTest.() -> Unit,
) {
    runComposeUiTest(
        config = ComposeUiTestConfig(inputMode = InputMode.Keyboard),
    ) {
        setMessagesCallsScreen(
            screenModel = createMessagesCallsScreenModel(initialUiState = everyPartCounted),
            layout = layout,
        )

        block()
    }
}

// The pixel under the middle of the ring on [side] of the node, halfway along that side.
private fun ComposeUiTest.ringPoint(node: SemanticsNodeInteraction, side: RingSide): IntOffset {
    val bounds = node.fetchSemanticsNode().boundsInRoot
    val outset = with(density) { RingMiddleOutset.toPx() }
    val centerX = bounds.center.x.roundToInt()
    val centerY = bounds.center.y.roundToInt()

    return when (side) {
        RingSide.Left -> IntOffset(x = floor(bounds.left - outset).toInt(), y = centerY)
        RingSide.Top -> IntOffset(x = centerX, y = floor(bounds.top - outset).toInt())
        RingSide.Bottom -> IntOffset(x = centerX, y = floor(bounds.bottom + outset).toInt())
    }
}

private fun ComposeUiTest.pixelAt(point: IntOffset): Color {
    return onRoot().captureToImage().toPixelMap()[point.x, point.y]
}
