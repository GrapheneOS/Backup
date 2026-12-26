package app.grapheneos.backup.ui.choose.messages.screen

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.msgs_attachments
import app.grapheneos.backup.ui.resources.msgs_attachments_meta
import app.grapheneos.backup.ui.resources.msgs_sms
import app.grapheneos.backup.ui.testutil.textLines
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

// Text keeps its real size only with native graphics.
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w320dp-h568dp-port")
internal class MessagesCallsScreenIndentTest {
    @Test
    fun attachmentsTitle_defaultText_isIndentedPastSmsTitle() {
        runComposeUiTest {
            val screenModel = createMessagesCallsScreenModel(initialUiState = everyPartCounted)

            setMessagesCallsScreen(screenModel = screenModel)
            val attachmentsTitleStart = titleStart(title = Res.string.msgs_attachments)
            val smsTitleStart = titleStart(title = Res.string.msgs_sms)

            assertTrue(actual = attachmentsTitleStart > smsTitleStart)
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-port-xxhdpi")
    fun attachmentsSize_phoneWindow_fitsOnOneLine() {
        runComposeUiTest {
            val screenModel = createMessagesCallsScreenModel(initialUiState = everyPartCounted)
            val attachmentsSize = getString(Res.string.msgs_attachments_meta, "1.1 GB")

            setMessagesCallsScreen(screenModel = screenModel)

            assertEquals(
                expected = listOf(attachmentsSize),
                actual = textLines(text = attachmentsSize),
            )
        }
    }

    @Test
    @Config(qualifiers = "w320dp-h568dp-port-xxhdpi", fontScale = 2f)
    fun attachmentsTitle_largeText_keepsWordsWhole() {
        runComposeUiTest {
            val screenModel = createMessagesCallsScreenModel(initialUiState = everyPartCounted)
            val attachmentsTitle = getString(Res.string.msgs_attachments)

            setMessagesCallsScreen(screenModel = screenModel)

            // A word split across lines comes back with a space inside it.
            assertEquals(
                expected = attachmentsTitle,
                actual = textLines(text = attachmentsTitle).joinToString(separator = " "),
            )
        }
    }
}

private suspend fun ComposeUiTest.titleStart(title: StringResource): Dp {
    return onNodeWithText(text = getString(title), useUnmergedTree = true)
        .getUnclippedBoundsInRoot()
        .left
}
