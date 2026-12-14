package app.grapheneos.backup.ui.common.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.common.icons.TouchAppIcon
import app.grapheneos.backup.ui.core.BackupPreviewTheme

internal val IllustratedPhoneSize = DpSize(width = 76.dp, height = 140.dp)

private val PhoneCornerRadius = 16.dp
private val PhoneOutlineWidth = 2.dp

private val ActiveRingWidth = 4.dp
private val ActiveRingInset = 7.dp
private val ActiveRingCornerRadius = PhoneCornerRadius + ActiveRingInset

@Composable
internal fun IllustratedPhone(
    active: Boolean,
    modifier: Modifier = Modifier,
    confirm: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(size = PhoneCornerRadius)

    Box(
        modifier = modifier
            .size(IllustratedPhoneSize)
            .then(
                when {
                    active -> {
                        Modifier
                            .border(
                                width = ActiveRingWidth,
                                color = colors.primary,
                                shape = RoundedCornerShape(size = ActiveRingCornerRadius),
                            )
                    }

                    else -> Modifier
                },
            )
            .padding(ActiveRingInset)
            .background(
                color = when {
                    active -> colors.primaryContainer
                    else -> colors.surfaceContainerHigh
                },
                shape = shape,
            )
            .border(width = PhoneOutlineWidth, color = colors.outline, shape = shape),
        contentAlignment = Alignment.Center,
    ) {
        if (confirm) {
            Icon(
                imageVector = TouchAppIcon,
                contentDescription = null,
                tint = when {
                    active -> colors.onPrimaryContainer
                    else -> colors.onSurfaceVariant
                },
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun IllustratedPhonePreview() {
    BackupPreviewTheme {
        Row(
            modifier = Modifier
                .padding(24.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            IllustratedPhone(
                active = false,
            )
            IllustratedPhone(
                active = true,
                confirm = true,
            )
        }
    }
}
