package app.grapheneos.backup.ui.start.screen

import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ComposeUiTestConfig
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.core.DeviceTheme
import app.grapheneos.backup.ui.navigation.WindowLayout
import app.grapheneos.backup.ui.navigation.compactLayout
import app.grapheneos.backup.ui.navigation.expandedLayout
import app.grapheneos.backup.ui.navigation.mediumLayout
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.start_body_device
import app.grapheneos.backup.ui.resources.start_opt_another_phone
import app.grapheneos.backup.ui.resources.start_opt_another_phone_sub
import app.grapheneos.backup.ui.resources.start_opt_computer
import app.grapheneos.backup.ui.resources.start_title_device
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w1280dp-h800dp-land")
internal class DeviceStartScreenTest {
    @Test
    fun options_expandedLayout_sitBesideHeading() {
        runDeviceStartScreenTest(
            layout = expandedLayout,
        ) {
            val heading = nodeBounds(resource = Res.string.start_title_device)
            val option = nodeBounds(resource = Res.string.start_opt_another_phone)

            assertTrue(actual = option.left >= heading.right)
        }
    }

    @Test
    @Config(qualifiers = "w800dp-h1280dp-port")
    fun options_mediumLayout_sitBelowHeading() {
        runDeviceStartScreenTest(
            layout = mediumLayout,
        ) {
            val heading = nodeBounds(resource = Res.string.start_title_device)
            val option = nodeBounds(resource = Res.string.start_opt_another_phone)

            assertTrue(actual = option.top >= heading.bottom)
        }
    }

    @Test
    @Config(qualifiers = "w800dp-h1280dp-port")
    fun options_mediumLayout_stayNearHeading() {
        runDeviceStartScreenTest(
            layout = mediumLayout,
        ) {
            val body = nodeBounds(resource = Res.string.start_body_device)
            val phone = nodeBounds(resource = Res.string.start_opt_another_phone)
            val computer = nodeBounds(resource = Res.string.start_opt_computer)
            val windowBottom = onRoot().getUnclippedBoundsInRoot().bottom

            assertTrue(actual = phone.top - body.bottom < windowBottom - computer.bottom)
        }
    }

    @Test
    @Config(qualifiers = "w412dp-h880dp-port")
    fun options_compactLayout_sitAtBottom() {
        runDeviceStartScreenTest(
            layout = compactLayout,
        ) {
            val body = nodeBounds(resource = Res.string.start_body_device)
            val phone = nodeBounds(resource = Res.string.start_opt_another_phone)
            val computer = nodeBounds(resource = Res.string.start_opt_computer)
            val windowBottom = onRoot().getUnclippedBoundsInRoot().bottom

            assertTrue(actual = windowBottom - computer.bottom < phone.top - body.bottom)
        }
    }

    @Test
    @Config(qualifiers = "w880dp-h412dp-land")
    fun options_expandedLayoutInShortWindow_fitInWindow() {
        runDeviceStartScreenTest(
            layout = expandedLayout,
        ) {
            val computer = nodeBounds(resource = Res.string.start_opt_computer)
            val windowBottom = onRoot().getUnclippedBoundsInRoot().bottom

            assertTrue(actual = computer.bottom <= windowBottom)
        }
    }

    @Test
    fun phoneOption_shown_isOneButtonWithBothTexts() {
        runDeviceStartScreenTest {
            val title = getString(Res.string.start_opt_another_phone)
            val supportingText = getString(Res.string.start_opt_another_phone_sub)
            val isButton = SemanticsMatcher.expectValue(
                key = SemanticsProperties.Role,
                expectedValue = Role.Button,
            )

            onNode(isButton and hasText(title) and hasText(supportingText)).assertIsDisplayed()
        }
    }

    @Test
    fun phoneOption_click_callsOnPhoneClick() {
        var clicked = false

        runDeviceStartScreenTest(
            onPhoneClick = { clicked = true },
        ) {
            onNodeWithText(getString(Res.string.start_opt_another_phone)).performClick()

            assertTrue(actual = clicked)
        }
    }

    @Test
    fun computerOption_click_callsOnComputerClick() {
        var clicked = false

        runDeviceStartScreenTest(
            onComputerClick = { clicked = true },
        ) {
            onNodeWithText(getString(Res.string.start_opt_computer)).performClick()

            assertTrue(actual = clicked)
        }
    }

    @Test
    fun phoneOption_keyboardFocus_drawsFocusRing() {
        runDeviceStartScreenTest {
            // The text matches the merged node of the whole option button.
            val phone = onNodeWithText(getString(Res.string.start_opt_another_phone))
            val bounds = phone.fetchSemanticsNode().boundsInRoot
            // The pixel column under the middle of the focus outline, which runs 3.5dp outside
            // the card's straight left edge.
            val x = with(density) { floor(bounds.left - 3.5.dp.toPx()).toInt() }
            val y = bounds.center.y.roundToInt()

            onNodeWithText(getString(Res.string.start_opt_computer)).requestFocus()
            val unfocusedPixel = onRoot().captureToImage().toPixelMap()[x, y]

            phone.requestFocus()

            assertNotEquals(
                illegal = unfocusedPixel,
                actual = onRoot().captureToImage().toPixelMap()[x, y],
            )
        }
    }
}

/**
 * The bounds of the node that shows [resource], including any part scrolled out of view. For an
 * option title, that node is the whole option button.
 */
private suspend fun ComposeUiTest.nodeBounds(resource: StringResource): DpRect {
    return onNodeWithText(getString(resource)).getUnclippedBoundsInRoot()
}

/** Shows the screen in [layout]; the default fits the window of the class qualifiers. */
private fun runDeviceStartScreenTest(
    layout: WindowLayout = expandedLayout,
    onPhoneClick: () -> Unit = {},
    onComputerClick: () -> Unit = {},
    block: suspend ComposeUiTest.() -> Unit,
) {
    runComposeUiTest(
        config = ComposeUiTestConfig(inputMode = InputMode.Keyboard),
    ) {
        setContent {
            DeviceTheme {
                DeviceStartScreen(
                    layout = layout,
                    onPhoneClick = onPhoneClick,
                    onComputerClick = onComputerClick,
                )
            }
        }

        block()
    }
}
