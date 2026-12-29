package app.grapheneos.backup.ui.core

import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_NIGHT_YES
import androidx.compose.ui.tooling.preview.AndroidUiModes.UI_MODE_TYPE_NORMAL
import androidx.compose.ui.tooling.preview.Preview
import app.grapheneos.backup.ui.navigation.WindowLayout
import app.grapheneos.backup.ui.navigation.WindowWidthClass

/** The layout of a screen in a [PreviewPhoneWindow]. */
internal val PreviewPhoneLayout = WindowLayout(
    widthClass = WindowWidthClass.Compact,
    short = false,
)

/** Previews a screen in the windows of a phone and a tablet, each in portrait and in landscape. */
@Preview(name = "Phone", widthDp = 412, heightDp = 880)
@Preview(name = "Phone landscape", widthDp = 880, heightDp = 412)
@Preview(name = "Tablet portrait", widthDp = 800, heightDp = 1280)
@Preview(name = "Tablet landscape", widthDp = 1280, heightDp = 800)
internal annotation class PreviewDeviceSizes

@Preview(name = "Phone light", widthDp = 412, heightDp = 880)
@Preview(
    name = "Phone dark",
    widthDp = 412,
    heightDp = 880,
    uiMode = UI_MODE_NIGHT_YES or UI_MODE_TYPE_NORMAL,
)
internal annotation class PreviewPhoneWindow

@Preview(name = "Phone landscape light", widthDp = 880, heightDp = 412)
@Preview(
    name = "Phone landscape dark",
    widthDp = 880,
    heightDp = 412,
    uiMode = UI_MODE_NIGHT_YES or UI_MODE_TYPE_NORMAL,
)
internal annotation class PreviewPhoneLandscapeWindow

@Preview(name = "Tablet landscape light", widthDp = 1280, heightDp = 800)
@Preview(
    name = "Tablet landscape dark",
    widthDp = 1280,
    heightDp = 800,
    uiMode = UI_MODE_NIGHT_YES or UI_MODE_TYPE_NORMAL,
)
internal annotation class PreviewTabletLandscapeWindow
