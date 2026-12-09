package app.grapheneos.backup.ui.navigation

import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.window.core.layout.WindowSizeClass

/**
 * The layout a screen takes in the window: compact under 600dp wide, medium under 840dp and
 * expanded from 840dp. A window under 480dp high is expanded from 600dp wide.
 */
internal enum class WindowLayout {
    /** A phone in portrait: one column across the window. */
    Compact,

    /** A tablet in portrait or a foldable: one pane, centered. */
    Medium,

    /** A tablet in landscape, a phone in landscape or a desktop window: two panes side by side. */
    Expanded,
}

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
    val isShort = isShortWindow(windowSizeClass = windowSizeClass)

    return when {
        !isMediumWide -> WindowLayout.Compact
        // A phone in landscape has no height to stack a picture or a hero above the content.
        isShort || isExpandedWide -> WindowLayout.Expanded
        else -> WindowLayout.Medium
    }
}

/** Whether the current window is under 480dp high, as a phone in landscape. */
@Composable
internal fun currentWindowIsShort(): Boolean {
    return isShortWindow(windowSizeClass = currentWindowAdaptiveInfoV2().windowSizeClass)
}

internal fun isShortWindow(windowSizeClass: WindowSizeClass): Boolean {
    return !windowSizeClass.isHeightAtLeastBreakpoint(
        heightDpBreakpoint = WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND,
    )
}
