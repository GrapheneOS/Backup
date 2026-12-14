package app.grapheneos.backup.ui.common.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.common.icons.TouchAppIcon
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.label_other_phone
import app.grapheneos.backup.ui.resources.label_this_device
import org.jetbrains.compose.resources.stringResource

private val PhoneSize = DpSize(width = 76.dp, height = 140.dp)
private val PhoneCornerRadius = 16.dp
private val PhoneOutlineWidth = 2.dp

private val ActiveRingWidth = 4.dp
private val ActiveRingInset = 7.dp
private val ActiveRingCornerRadius = PhoneCornerRadius + ActiveRingInset

@Composable
internal fun IllustratedPhone(
    label: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    confirm: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        val shape = RoundedCornerShape(size = PhoneCornerRadius)

        Box(
            modifier = Modifier
                .size(PhoneSize)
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
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = when {
                active -> FontWeight.Bold
                else -> FontWeight.Normal
            },
        )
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
                label = stringResource(Res.string.label_this_device),
                active = false,
            )
            IllustratedPhone(
                label = stringResource(Res.string.label_other_phone),
                active = true,
                confirm = true,
            )
        }
    }
}
