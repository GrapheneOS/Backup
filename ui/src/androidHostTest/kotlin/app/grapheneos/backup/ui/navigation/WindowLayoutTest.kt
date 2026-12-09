package app.grapheneos.backup.ui.navigation

import androidx.window.core.layout.WindowSizeClass
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

internal class WindowLayoutTest {
    @Test
    fun windowLayout_under600Wide_isCompact() {
        val windowSizeClass = WindowSizeClass(
            minWidthDp = 0,
            minHeightDp = WindowSizeClass.HEIGHT_DP_EXPANDED_LOWER_BOUND,
        )

        val layout = windowLayout(windowSizeClass = windowSizeClass)

        assertEquals(
            expected = WindowLayout.Compact,
            actual = layout,
        )
    }

    @Test
    fun windowLayout_600Wide_isMedium() {
        val windowSizeClass = WindowSizeClass(
            minWidthDp = WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND,
            minHeightDp = WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND,
        )

        val layout = windowLayout(windowSizeClass = windowSizeClass)

        assertEquals(
            expected = WindowLayout.Medium,
            actual = layout,
        )
    }

    @Test
    fun windowLayout_840Wide_isExpanded() {
        val windowSizeClass = WindowSizeClass(
            minWidthDp = WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND,
            minHeightDp = WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND,
        )

        val layout = windowLayout(windowSizeClass = windowSizeClass)

        assertEquals(
            expected = WindowLayout.Expanded,
            actual = layout,
        )
    }

    @Test
    fun windowLayout_under480HighAnd600Wide_isExpanded() {
        val windowSizeClass = WindowSizeClass(
            minWidthDp = WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND,
            minHeightDp = 0,
        )

        val layout = windowLayout(windowSizeClass = windowSizeClass)

        assertEquals(
            expected = WindowLayout.Expanded,
            actual = layout,
        )
    }

    @Test
    fun windowLayout_under480HighAnd840Wide_isExpanded() {
        val windowSizeClass = WindowSizeClass(
            minWidthDp = WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND,
            minHeightDp = 0,
        )

        val layout = windowLayout(windowSizeClass = windowSizeClass)

        assertEquals(
            expected = WindowLayout.Expanded,
            actual = layout,
        )
    }

    @Test
    fun windowLayout_under480HighAndUnder600Wide_isCompact() {
        val windowSizeClass = WindowSizeClass(
            minWidthDp = 0,
            minHeightDp = 0,
        )

        val layout = windowLayout(windowSizeClass = windowSizeClass)

        assertEquals(
            expected = WindowLayout.Compact,
            actual = layout,
        )
    }

    @Test
    fun isShortWindow_under480High_isTrue() {
        val windowSizeClass = WindowSizeClass(
            minWidthDp = WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND,
            minHeightDp = 0,
        )

        val short = isShortWindow(windowSizeClass = windowSizeClass)

        assertTrue(actual = short)
    }

    @Test
    fun isShortWindow_480High_isFalse() {
        val windowSizeClass = WindowSizeClass(
            minWidthDp = WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND,
            minHeightDp = WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND,
        )

        val short = isShortWindow(windowSizeClass = windowSizeClass)

        assertFalse(actual = short)
    }
}
