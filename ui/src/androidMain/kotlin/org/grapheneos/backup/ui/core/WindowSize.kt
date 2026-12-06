package org.grapheneos.backup.ui.core

import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.window.core.layout.WindowSizeClass

/** The window is expanded in width and at least medium in height, as a tablet in landscape. */
@Composable
internal fun isExpandedWindow(): Boolean {
    return currentWindowAdaptiveInfoV2().windowSizeClass.isAtLeastBreakpoint(
        widthDpBreakpoint = WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND,
        heightDpBreakpoint = WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND,
    )
}
