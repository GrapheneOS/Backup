package app.grapheneos.backup.ui.core

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily

internal val Typography.bodySmallMonospace: TextStyle
    get() {
        return bodySmall.copy(fontFamily = FontFamily.Monospace)
    }
