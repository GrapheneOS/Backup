package app.grapheneos.backup.ui.start.screen

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.core.DeviceTheme
import app.grapheneos.backup.ui.navigation.shortExpandedLayout
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.start_body_device
import app.grapheneos.backup.ui.resources.start_opt_another_phone
import app.grapheneos.backup.ui.resources.start_opt_another_phone_sub
import app.grapheneos.backup.ui.resources.start_opt_computer
import app.grapheneos.backup.ui.resources.start_opt_computer_sub
import app.grapheneos.backup.ui.resources.start_title_device
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

// Text keeps its real size only with native graphics. Robolectric draws no system bars, so each
// window is the app's window less its bars: a 600dp window with navigation buttons leaves 520dp.
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
internal class DeviceStartScreenShortWindowTest {
    @Test
    @Config(qualifiers = "w520dp-h336dp-land")
    fun texts_narrowPanes_keepWholeWords() {
        runComposeUiTest {
            showShortStartScreen()

            assertWholeWords()
        }
    }

    @Test
    @Config(qualifiers = "w520dp-h336dp-land", fontScale = 2f)
    fun texts_narrowPanesLargeText_keepWholeWords() {
        runComposeUiTest {
            showShortStartScreen()

            assertWholeWords()
        }
    }

    @Test
    @Config(qualifiers = "w568dp-h312dp-land", fontScale = 2f)
    fun texts_gestureNavigationPanesLargeText_keepWholeWords() {
        runComposeUiTest {
            showShortStartScreen()

            assertWholeWords()
        }
    }

    @Test
    @Config(qualifiers = "w880dp-h412dp-land")
    fun phoneOption_phoneLandscape_keepsIconBesideTexts() {
        runComposeUiTest {
            showShortStartScreen()

            val title = getString(Res.string.start_opt_another_phone)
            val option = onNodeWithText(title).getUnclippedBoundsInRoot()
            val titleText = onNodeWithText(text = title, useUnmergedTree = true)
                .getUnclippedBoundsInRoot()

            assertTrue(actual = titleText.left - option.left > OptionIconSize)
        }
    }

    @Test
    @Config(qualifiers = "w568dp-h252dp-land")
    fun heading_shortPanes_staysInView() {
        runComposeUiTest {
            showShortStartScreen()

            assertHeadingInView()
        }
    }

    @Test
    @Config(qualifiers = "w768dp-h312dp-land", fontScale = 2f)
    fun heading_shortWidePanesLargeText_staysInView() {
        runComposeUiTest {
            showShortStartScreen()

            assertHeadingInView()
        }
    }

    @Test
    @Config(qualifiers = "w520dp-h296dp-land", fontScale = 2f)
    fun heading_shortNarrowPanesLargeText_staysInView() {
        runComposeUiTest {
            showShortStartScreen()

            assertHeadingInView()
        }
    }

    @Test
    @Config(qualifiers = "w568dp-h252dp-land")
    fun body_shortPanes_staysInView() {
        runComposeUiTest {
            showShortStartScreen()

            val body = onNodeWithText(text = getString(Res.string.start_body_device))

            assertEquals(
                expected = body.getUnclippedBoundsInRoot(),
                actual = body.getBoundsInRoot(),
            )
        }
    }

    @Test
    @Config(qualifiers = "w568dp-h252dp-land")
    fun body_shortPanes_fitsOnFirstFrame() {
        runComposeUiTest {
            // A layout that settles on a later frame would show the body clipped first.
            mainClock.autoAdvance = false
            showShortStartScreen()

            val body = onNodeWithText(text = getString(Res.string.start_body_device))

            assertEquals(
                expected = body.getUnclippedBoundsInRoot(),
                actual = body.getBoundsInRoot(),
            )
        }
    }

    @Test
    @Config(qualifiers = "w880dp-h412dp-land")
    fun heading_phoneLandscape_keepsIconAndMargins() {
        runComposeUiTest {
            showShortStartScreen()

            val heading = onNode(matcher = isHeading()).getUnclippedBoundsInRoot()

            assertTrue(actual = heading.top >= PanesMargin + LargeHeroIconSize + HeadingSpacing)
        }
    }

    @Test
    @Config(qualifiers = "w520dp-h276dp-land", fontScale = 2f)
    fun phoneOption_shortNarrowPanesLargeText_staysInView() {
        runComposeUiTest {
            showShortStartScreen()

            val title = onNodeWithText(
                text = getString(Res.string.start_opt_another_phone),
                useUnmergedTree = true,
            )

            assertEquals(
                expected = title.getUnclippedBoundsInRoot(),
                actual = title.getBoundsInRoot(),
            )
        }
    }
}

private val OptionIconSize = 56.dp

private val PanesMargin = 24.dp
private val LargeHeroIconSize = 96.dp
private val HeadingSpacing = 16.dp

private val wholeWordTexts = listOf(
    Res.string.start_title_device,
    Res.string.start_opt_another_phone,
    Res.string.start_opt_another_phone_sub,
    Res.string.start_opt_computer,
    Res.string.start_opt_computer_sub,
)

private suspend fun ComposeUiTest.assertWholeWords() {
    for (resource in wholeWordTexts) {
        val label = getString(resource)

        assertEquals(
            expected = label,
            actual = wrappedText(label = label),
        )
    }
}

private fun ComposeUiTest.assertHeadingInView() {
    val heading = onNode(matcher = isHeading())

    assertEquals(
        expected = heading.getUnclippedBoundsInRoot(),
        actual = heading.getBoundsInRoot(),
    )
}

private fun ComposeUiTest.showShortStartScreen() {
    setContent {
        DeviceTheme {
            DeviceStartScreen(
                layout = shortExpandedLayout,
                onPhoneClick = {},
                onComputerClick = {},
            )
        }
    }
}

// A word split across lines comes back with a space inside it.
private fun ComposeUiTest.wrappedText(label: String): String {
    val results = mutableListOf<TextLayoutResult>()

    onNodeWithText(text = label, useUnmergedTree = true)
        .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { read -> read(results) }

    val result = results.single()

    return List(result.lineCount) { line ->
        label.substring(
            startIndex = result.getLineStart(line),
            endIndex = result.getLineEnd(line),
        ).trim()
    }.joinToString(separator = " ")
}
