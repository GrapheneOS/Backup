package app.grapheneos.backup.ui.core

import androidx.compose.ui.tooling.preview.Preview

/**
 * Previews a screen at the window size of a phone and of a tablet, each in portrait and in
 * landscape.
 * Wrap it in [DeviceTheme].
 */
@Preview(name = "Phone", widthDp = 412, heightDp = 880)
@Preview(name = "Phone landscape", widthDp = 880, heightDp = 412)
@Preview(name = "Tablet portrait", widthDp = 800, heightDp = 1280)
@Preview(name = "Tablet landscape", widthDp = 1280, heightDp = 800)
internal annotation class PreviewDeviceSizes
