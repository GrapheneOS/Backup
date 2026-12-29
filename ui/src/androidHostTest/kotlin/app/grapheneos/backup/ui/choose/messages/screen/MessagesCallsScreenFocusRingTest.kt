package app.grapheneos.backup.ui.choose.messages.screen

import androidx.compose.ui.input.InputMode
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ComposeUiTestConfig
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import app.grapheneos.backup.ui.navigation.WindowLayout
import app.grapheneos.backup.ui.navigation.compactLayout
import app.grapheneos.backup.ui.navigation.shortExpandedLayout
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.cd_back
import app.grapheneos.backup.ui.resources.msgs_attachments
import app.grapheneos.backup.ui.resources.msgs_calls
import app.grapheneos.backup.ui.resources.msgs_sms
import app.grapheneos.backup.ui.testutil.RingSide
import app.grapheneos.backup.ui.testutil.pixelAt
import app.grapheneos.backup.ui.testutil.ringPoint
import kotlin.test.Test
import kotlin.test.assertNotEquals
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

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
