package app.grapheneos.backup.ui.navigation

import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.window.core.layout.WindowSizeClass

/**
 * The layout a screen takes in the window: compact under 600dp wide, medium under 840dp and
 * expanded from 840dp. A window under 480dp high stays compact.
 */
internal enum class WindowLayout {
    /** A phone: one column across the window. */
    Compact,

    /** A tablet in portrait or a foldable: one pane, centered. */
    Medium,

    /** A tablet in landscape or a desktop window: two panes side by side. */
    Expanded,
}

/** The layout of the current window, which a navigation entry passes to its screen. */
@Composable
internal fun currentWindowLayout(): WindowLayout {
    return windowLayout(windowSizeClass = currentWindowAdaptiveInfoV2().windowSizeClass)
}

internal fun windowLayout(windowSizeClass: WindowSizeClass): WindowLayout {
    val isExpanded = windowSizeClass.isAtLeastBreakpoint(
        widthDpBreakpoint = WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND,
        heightDpBreakpoint = WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND,
    )
    val isMedium = windowSizeClass.isAtLeastBreakpoint(
        widthDpBreakpoint = WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND,
        heightDpBreakpoint = WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND,
    )

    return when {
        isExpanded -> WindowLayout.Expanded
        isMedium -> WindowLayout.Medium
        else -> WindowLayout.Compact
    }
}
