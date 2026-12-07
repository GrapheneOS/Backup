package app.grapheneos.backup.ui.navigation

import androidx.window.core.layout.WindowSizeClass
import kotlin.test.Test
import kotlin.test.assertEquals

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
    fun windowLayout_under480High_isCompact() {
        val windowSizeClass = WindowSizeClass(
            minWidthDp = WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND,
            minHeightDp = 0,
        )

        val layout = windowLayout(windowSizeClass = windowSizeClass)

        assertEquals(
            expected = WindowLayout.Compact,
            actual = layout,
        )
    }
}
