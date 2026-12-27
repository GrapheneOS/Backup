package app.grapheneos.backup.ui.common.components

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.common.icons.InfoIcon
import app.grapheneos.backup.ui.core.DeviceTheme
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.folders_note
import app.grapheneos.backup.ui.resources.settings_security_body
import app.grapheneos.backup.ui.resources.settings_security_title
import app.grapheneos.backup.ui.testutil.textLayoutResult
import kotlin.test.Test
import kotlin.test.assertEquals
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val NOTE_TAG = "note"

private val IconStart = 20.dp
private val IconSize = 24.dp

private val CenterTolerance = 1.dp

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp-port-xhdpi", fontScale = 2f)
internal class NoteTest {
    @Test
    fun icon_largeTextWithTitle_isCenteredOnTitle() {
        runComposeUiTest {
            setNote(title = Res.string.settings_security_title)

            assertIconCenteredOnFirstLine(
                text = getString(Res.string.settings_security_title),
            )
        }
    }

    @Test
    fun icon_largeTextWithoutTitle_isCenteredOnFirstLineOfBody() {
        runComposeUiTest {
            setNote(title = null)

            assertIconCenteredOnFirstLine(
                text = getString(Res.string.settings_security_body),
            )
        }
    }

    @Test
    fun footnoteIcon_largeText_isCenteredOnFirstLine() {
        runComposeUiTest {
            setContent {
                DeviceTheme {
                    Footnote(
                        icon = InfoIcon,
                        text = Res.string.folders_note,
                        modifier = Modifier
                            .testTag(NOTE_TAG)
                            .padding(horizontal = IconStart),
                    )
                }
            }

            assertIconCenteredOnFirstLine(
                text = getString(Res.string.folders_note),
            )
        }
    }
}

private fun ComposeUiTest.setNote(title: StringResource?) {
    setContent {
        DeviceTheme {
            PlainNote(
                // Its circle is as tall above the middle as below it.
                icon = InfoIcon,
                text = Res.string.settings_security_body,
                modifier = Modifier
                    .testTag(NOTE_TAG),
                title = title,
            )
        }
    }
}

private fun ComposeUiTest.assertIconCenteredOnFirstLine(text: String) {
    val textTop = onNodeWithText(text = text, useUnmergedTree = true)
        .fetchSemanticsNode()
        .positionInRoot.y
    val noteTop = onNodeWithTag(testTag = NOTE_TAG).fetchSemanticsNode().positionInRoot.y
    val firstLineBottom = textLayoutResult(text = text).getLineBottom(lineIndex = 0)

    assertEquals(
        expected = textTop - noteTop + firstLineBottom / 2,
        actual = iconCenter(),
        absoluteTolerance = with(density) { CenterTolerance.toPx() },
    )
}

// The icon has no semantics node, so this looks for the rows of pixels it is drawn in.
private fun ComposeUiTest.iconCenter(): Float {
    val pixels = onNodeWithTag(testTag = NOTE_TAG).captureToImage().toPixelMap()
    val start = with(density) { IconStart.roundToPx() }
    val end = start + with(density) { IconSize.roundToPx() }
    val background = pixels[start, start]

    val iconRows = (0 until pixels.height).filter { y ->
        (start until end).any { x -> pixels[x, y] != background }
    }

    return (iconRows.first() + iconRows.last() + 1) / 2f
}
