package app.grapheneos.backup.ui.navigation

/**
 * Compact under 600dp wide, medium under 840dp and expanded from 840dp. A window under 480dp
 * high is expanded from 600dp wide.
 */
internal enum class WindowWidthClass {
    /** A phone in portrait: one column across the window. */
    Compact,

    /** A tablet in portrait or a foldable: one pane, centered. */
    Medium,

    /** A tablet in landscape, a phone in landscape or a desktop window: two panes side by side. */
    Expanded,
}
