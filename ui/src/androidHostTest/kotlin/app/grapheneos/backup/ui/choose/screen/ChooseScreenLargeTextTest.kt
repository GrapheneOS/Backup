package app.grapheneos.backup.ui.choose.screen

import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import app.grapheneos.backup.ui.navigation.WindowLayout
import app.grapheneos.backup.ui.navigation.shortCompactLayout
import app.grapheneos.backup.ui.navigation.shortExpandedLayout
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.choose_action_start
import app.grapheneos.backup.ui.resources.choose_title_device
import kotlin.test.Test
import kotlin.test.assertEquals
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

// Text keeps its real size only with native graphics.
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
internal class ChooseScreenLargeTextTest {
    @Test
    @Config(qualifiers = "w256dp-h276dp-port-xhdpi", fontScale = 2f)
    fun heading_narrowShortWindowLargeText_staysInView() {
        assertStaysInView(text = Res.string.choose_title_device, layout = shortCompactLayout)
    }

    @Test
    @Config(qualifiers = "w256dp-h276dp-port-xhdpi", fontScale = 2f)
    fun startButton_narrowShortWindowLargeText_staysInView() {
        assertStaysInView(text = Res.string.choose_action_start, layout = shortCompactLayout)
    }

    @Test
    @Config(qualifiers = "w320dp-h248dp-land-xhdpi", fontScale = 2f)
    fun heading_smallShortWindowLargeText_staysInView() {
        assertStaysInView(text = Res.string.choose_title_device, layout = shortCompactLayout)
    }

    @Test
    @Config(qualifiers = "w320dp-h248dp-land-xhdpi", fontScale = 2f)
    fun startButton_smallShortWindowLargeText_staysInView() {
        assertStaysInView(text = Res.string.choose_action_start, layout = shortCompactLayout)
    }

    @Test
    @Config(qualifiers = "w568dp-h252dp-land-xhdpi", fontScale = 2f)
    fun heading_wideShortWindowLargeText_staysInView() {
        assertStaysInView(text = Res.string.choose_title_device, layout = shortCompactLayout)
    }

    @Test
    @Config(qualifiers = "w568dp-h252dp-land-xhdpi", fontScale = 2f)
    fun startButton_wideShortWindowLargeText_staysInView() {
        assertStaysInView(text = Res.string.choose_action_start, layout = shortCompactLayout)
    }

    @Test
    @Config(qualifiers = "w880dp-h412dp-land-xhdpi", fontScale = 2f)
    fun heading_phoneLandscapeLargeText_staysInView() {
        assertStaysInView(text = Res.string.choose_title_device, layout = shortExpandedLayout)
    }

    @Test
    @Config(qualifiers = "w880dp-h412dp-land-xhdpi", fontScale = 2f)
    fun startButton_phoneLandscapeLargeText_staysInView() {
        assertStaysInView(text = Res.string.choose_action_start, layout = shortExpandedLayout)
    }

    private fun assertStaysInView(
        text: StringResource,
        layout: WindowLayout,
    ) {
        runComposeUiTest {
            setChooseScreen(
                screenModel = createChooseScreenModel(initialUiState = everyCategoryCounted),
                layout = layout,
            )

            val node = onNodeWithText(getString(text))

            assertEquals(
                expected = node.getUnclippedBoundsInRoot(),
                actual = node.getBoundsInRoot(),
            )
        }
    }
}
