package app.grapheneos.backup.ui.common.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.common.icons.CloseIcon
import app.grapheneos.backup.ui.core.BackupPreviewTheme

private val CableStrokeWidth = 2.dp
private val CableDashLength = 8.dp
private val CableDashGap = 5.dp

private val ErrorBadgeSize = 32.dp

private val PreviewCableWidth = 84.dp

@Composable
internal fun IllustratedCable(
    dashed: Boolean,
    failed: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(CableStrokeWidth),
        ) {
            drawLine(
                color = when {
                    dashed -> colors.outline
                    else -> colors.primary
                },
                start = Offset(x = 0f, y = size.height / 2),
                end = Offset(x = size.width, y = size.height / 2),
                strokeWidth = CableStrokeWidth.toPx(),
                pathEffect = when {
                    dashed -> {
                        PathEffect.dashPathEffect(
                            floatArrayOf(CableDashLength.toPx(), CableDashGap.toPx()),
                        )
                    }

                    else -> null
                },
            )
        }

        if (failed) {
            Icon(
                imageVector = CloseIcon,
                contentDescription = null,
                modifier = Modifier
                    .size(ErrorBadgeSize)
                    .background(color = colors.errorContainer, shape = CircleShape)
                    .padding(6.dp),
                tint = colors.onErrorContainer,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun IllustratedCablePreview() {
    BackupPreviewTheme {
        Column(
            modifier = Modifier
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            IllustratedCable(
                dashed = false,
                failed = false,
                modifier = Modifier
                    .width(PreviewCableWidth),
            )
            IllustratedCable(
                dashed = true,
                failed = false,
                modifier = Modifier
                    .width(PreviewCableWidth),
            )
            IllustratedCable(
                dashed = true,
                failed = true,
                modifier = Modifier
                    .width(PreviewCableWidth),
            )
        }
    }
}
