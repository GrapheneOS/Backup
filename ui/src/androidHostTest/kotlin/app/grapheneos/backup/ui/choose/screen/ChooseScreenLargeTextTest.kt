package app.grapheneos.backup.ui.choose.screen

import app.grapheneos.backup.ui.navigation.shortCompactLayout
import app.grapheneos.backup.ui.navigation.shortExpandedLayout
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.choose_action_start
import app.grapheneos.backup.ui.resources.choose_title_device
import kotlin.test.Test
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
        assertTextStaysInView(
            text = Res.string.choose_title_device,
            uiState = everyCategoryCounted,
            layout = shortCompactLayout,
        )
    }

    @Test
    @Config(qualifiers = "w256dp-h276dp-port-xhdpi", fontScale = 2f)
    fun startButton_narrowShortWindowLargeText_staysInView() {
        assertTextStaysInView(
            text = Res.string.choose_action_start,
            uiState = everyCategoryCounted,
            layout = shortCompactLayout,
        )
    }

    @Test
    @Config(qualifiers = "w320dp-h248dp-land-xhdpi", fontScale = 2f)
    fun heading_smallShortWindowLargeText_staysInView() {
        assertTextStaysInView(
            text = Res.string.choose_title_device,
            uiState = everyCategoryCounted,
            layout = shortCompactLayout,
        )
    }

    @Test
    @Config(qualifiers = "w320dp-h248dp-land-xhdpi", fontScale = 2f)
    fun startButton_smallShortWindowLargeText_staysInView() {
        assertTextStaysInView(
            text = Res.string.choose_action_start,
            uiState = everyCategoryCounted,
            layout = shortCompactLayout,
        )
    }

    @Test
    @Config(qualifiers = "w568dp-h252dp-land-xhdpi", fontScale = 2f)
    fun heading_wideShortWindowLargeText_staysInView() {
        assertTextStaysInView(
            text = Res.string.choose_title_device,
            uiState = everyCategoryCounted,
            layout = shortCompactLayout,
        )
    }

    @Test
    @Config(qualifiers = "w568dp-h252dp-land-xhdpi", fontScale = 2f)
    fun startButton_wideShortWindowLargeText_staysInView() {
        assertTextStaysInView(
            text = Res.string.choose_action_start,
            uiState = everyCategoryCounted,
            layout = shortCompactLayout,
        )
    }

    @Test
    @Config(qualifiers = "w880dp-h412dp-land-xhdpi", fontScale = 2f)
    fun heading_phoneLandscapeLargeText_staysInView() {
        assertTextStaysInView(
            text = Res.string.choose_title_device,
            uiState = everyCategoryCounted,
            layout = shortExpandedLayout,
        )
    }

    @Test
    @Config(qualifiers = "w880dp-h412dp-land-xhdpi", fontScale = 2f)
    fun startButton_phoneLandscapeLargeText_staysInView() {
        assertTextStaysInView(
            text = Res.string.choose_action_start,
            uiState = everyCategoryCounted,
            layout = shortExpandedLayout,
        )
    }
}
