package app.grapheneos.backup.ui.navigation

import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.window.core.layout.WindowSizeClass

/** The layout of the current window, which a navigation entry passes to its screen. */
@Composable
internal fun currentWindowLayout(): WindowLayout {
    return windowLayout(windowSizeClass = currentWindowAdaptiveInfoV2().windowSizeClass)
}

internal fun windowLayout(windowSizeClass: WindowSizeClass): WindowLayout {
    val isMediumWide = windowSizeClass.isWidthAtLeastBreakpoint(
        widthDpBreakpoint = WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND,
    )
    val isExpandedWide = windowSizeClass.isWidthAtLeastBreakpoint(
        widthDpBreakpoint = WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND,
    )
    val isShort = !windowSizeClass.isHeightAtLeastBreakpoint(
        heightDpBreakpoint = WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND,
    )
    val widthClass = when {
        !isMediumWide -> WindowWidthClass.Compact
        // A phone in landscape has no height to stack a picture or a hero above the content.
        isShort || isExpandedWide -> WindowWidthClass.Expanded
        else -> WindowWidthClass.Medium
    }

    return WindowLayout(
        widthClass = widthClass,
        short = isShort,
    )
}
