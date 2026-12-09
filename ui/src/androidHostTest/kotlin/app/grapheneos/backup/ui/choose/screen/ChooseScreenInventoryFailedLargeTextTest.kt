package app.grapheneos.backup.ui.choose.screen

import app.grapheneos.backup.ui.navigation.shortCompactLayout
import app.grapheneos.backup.ui.navigation.shortExpandedLayout
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.action_try_again
import app.grapheneos.backup.ui.resources.p_inventory_title
import kotlin.test.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

// Text keeps its real size only with native graphics.
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
internal class ChooseScreenInventoryFailedLargeTextTest {
    @Test
    @Config(qualifiers = "w256dp-h276dp-port-xhdpi", fontScale = 2f)
    fun heading_narrowShortWindowLargeText_staysInView() {
        assertTextStaysInView(
            text = Res.string.p_inventory_title,
            uiState = inventoryFailed,
            layout = shortCompactLayout,
        )
    }

    @Test
    @Config(qualifiers = "w256dp-h276dp-port-xhdpi", fontScale = 2f)
    fun tryAgainButton_narrowShortWindowLargeText_staysInView() {
        assertTextStaysInView(
            text = Res.string.action_try_again,
            uiState = inventoryFailed,
            layout = shortCompactLayout,
        )
    }

    @Test
    @Config(qualifiers = "w320dp-h248dp-land-xhdpi", fontScale = 2f)
    fun heading_smallShortWindowLargeText_staysInView() {
        assertTextStaysInView(
            text = Res.string.p_inventory_title,
            uiState = inventoryFailed,
            layout = shortCompactLayout,
        )
    }

    @Test
    @Config(qualifiers = "w320dp-h248dp-land-xhdpi", fontScale = 2f)
    fun tryAgainButton_smallShortWindowLargeText_staysInView() {
        assertTextStaysInView(
            text = Res.string.action_try_again,
            uiState = inventoryFailed,
            layout = shortCompactLayout,
        )
    }

    @Test
    @Config(qualifiers = "w568dp-h252dp-land-xhdpi", fontScale = 2f)
    fun heading_wideShortWindowLargeText_staysInView() {
        assertTextStaysInView(
            text = Res.string.p_inventory_title,
            uiState = inventoryFailed,
            layout = shortCompactLayout,
        )
    }

    @Test
    @Config(qualifiers = "w568dp-h252dp-land-xhdpi", fontScale = 2f)
    fun tryAgainButton_wideShortWindowLargeText_staysInView() {
        assertTextStaysInView(
            text = Res.string.action_try_again,
            uiState = inventoryFailed,
            layout = shortCompactLayout,
        )
    }

    @Test
    @Config(qualifiers = "w880dp-h412dp-land-xhdpi", fontScale = 2f)
    fun heading_phoneLandscapeLargeText_staysInView() {
        assertTextStaysInView(
            text = Res.string.p_inventory_title,
            uiState = inventoryFailed,
            layout = shortExpandedLayout,
        )
    }

    @Test
    @Config(qualifiers = "w880dp-h412dp-land-xhdpi", fontScale = 2f)
    fun tryAgainButton_phoneLandscapeLargeText_staysInView() {
        assertTextStaysInView(
            text = Res.string.action_try_again,
            uiState = inventoryFailed,
            layout = shortExpandedLayout,
        )
    }
}
