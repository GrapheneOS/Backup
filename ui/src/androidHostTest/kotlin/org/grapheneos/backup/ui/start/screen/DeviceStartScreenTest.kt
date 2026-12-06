package org.grapheneos.backup.ui.start.screen

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ComposeUiTestConfig
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import org.grapheneos.backup.ui.core.DeviceTheme
import org.grapheneos.backup.ui.resources.Res
import org.grapheneos.backup.ui.resources.action_skip
import org.grapheneos.backup.ui.resources.start_opt_computer
import org.grapheneos.backup.ui.resources.start_opt_old_phone
import org.grapheneos.backup.ui.resources.start_opt_old_phone_sub
import org.grapheneos.backup.ui.resources.start_title_device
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
    fun options_tabletLandscape_sitBesideHeading() {
        runDeviceStartScreenTest {
            val heading = textBounds(resource = Res.string.start_title_device)
            val option = textBounds(resource = Res.string.start_opt_old_phone)

            assertTrue(actual = option.left >= heading.right)
        }
    }

    @Test
    @Config(qualifiers = "w800dp-h1280dp-port")
    fun options_tabletPortrait_sitBelowHeading() {
        runDeviceStartScreenTest {
            val heading = textBounds(resource = Res.string.start_title_device)
            val option = textBounds(resource = Res.string.start_opt_old_phone)

            assertTrue(actual = option.top >= heading.bottom)
        }
    }

    @Test
    @Config(qualifiers = "w880dp-h412dp-land")
    fun options_phoneLandscape_sitBelowHeading() {
        runDeviceStartScreenTest {
            val heading = textBounds(resource = Res.string.start_title_device)
            val option = textBounds(resource = Res.string.start_opt_old_phone)

            assertTrue(actual = option.top >= heading.bottom)
        }
    }

    @Test
    fun oldPhoneOption_shown_isOneButtonWithBothTexts() {
        runDeviceStartScreenTest {
            val title = getString(Res.string.start_opt_old_phone)
            val supportingText = getString(Res.string.start_opt_old_phone_sub)
            val isButton = SemanticsMatcher.expectValue(
                key = SemanticsProperties.Role,
                expectedValue = Role.Button,
            )

            onNode(isButton and hasText(title) and hasText(supportingText)).assertIsDisplayed()
        }
    }

    @Test
    fun oldPhoneOption_click_callsOnOldPhoneClick() {
        var clicked = false

        runDeviceStartScreenTest(
            onOldPhoneClick = { clicked = true },
        ) {
            onNodeWithText(getString(Res.string.start_opt_old_phone)).performClick()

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
    fun skip_withoutSkipAction_isHidden() {
        runDeviceStartScreenTest(
            onSkipClick = null,
        ) {
            onNodeWithText(getString(Res.string.action_skip)).assertDoesNotExist()
        }
    }

    @Test
    fun skip_click_callsOnSkipClick() {
        var clicked = false

        runDeviceStartScreenTest(
            onSkipClick = { clicked = true },
        ) {
            onNodeWithText(getString(Res.string.action_skip)).performClick()

            assertTrue(actual = clicked)
        }
    }

    @Test
    fun skip_tabletLandscape_isReadAfterOptions() {
        runDeviceStartScreenTest {
            val skip = onNodeWithText(getString(Res.string.action_skip)).fetchSemanticsNode()
            val option = onNodeWithText(getString(Res.string.start_opt_old_phone))
                .fetchSemanticsNode()

            assertTrue(actual = skip.traversalIndex() > option.traversalIndex())
        }
    }

    @Test
    fun oldPhoneOption_keyboardFocus_drawsFocusRing() {
        runDeviceStartScreenTest {
            val phone = onNodeWithText(getString(Res.string.start_opt_old_phone))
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

private suspend fun ComposeUiTest.textBounds(resource: StringResource): Rect {
    return onNodeWithText(getString(resource))
        .fetchSemanticsNode()
        .boundsInRoot
}

private fun SemanticsNode.traversalIndex(): Float {
    return config.getOrElse(
        key = SemanticsProperties.TraversalIndex,
        defaultValue = { 0f },
    )
}

private fun runDeviceStartScreenTest(
    onOldPhoneClick: () -> Unit = {},
    onComputerClick: () -> Unit = {},
    onSkipClick: (() -> Unit)? = {},
    block: suspend ComposeUiTest.() -> Unit,
) {
    runComposeUiTest(
        config = ComposeUiTestConfig(inputMode = InputMode.Keyboard),
    ) {
        setContent {
            DeviceTheme {
                DeviceStartScreen(
                    onOldPhoneClick = onOldPhoneClick,
                    onComputerClick = onComputerClick,
                    onSkipClick = onSkipClick,
                )
            }
        }

        block()
    }
}
