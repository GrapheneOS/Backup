package app.grapheneos.backup.ui.common.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalDensity

private const val LARGE_FONT_SCALE = 1.5f

@Composable
@ReadOnlyComposable
internal fun isLargeFont(): Boolean {
    return LocalDensity.current.fontScale >= LARGE_FONT_SCALE
}
