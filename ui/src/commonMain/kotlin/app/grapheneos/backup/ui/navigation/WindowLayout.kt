package app.grapheneos.backup.ui.navigation

import androidx.compose.runtime.Immutable

/** The layout a screen takes in the window; [short] is under 480dp high, as a phone in landscape. */
@Immutable
internal data class WindowLayout(
    val widthClass: WindowWidthClass,
    val short: Boolean,
)
