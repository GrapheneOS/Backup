package app.grapheneos.backup.ui.common.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.common.icons.SmsIcon
import app.grapheneos.backup.ui.core.BackupPreviewTheme

@Composable
internal fun CategoryIcon(
    icon: ImageVector,
    checked: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val containerColor = when {
        checked -> colors.primaryContainer
        else -> colors.surfaceContainerHighest
    }
    val contentColor = when {
        checked -> colors.onPrimaryContainer
        else -> colors.onSurfaceVariant
    }

    CircleIcon(
        icon = icon,
        containerColor = containerColor,
        contentColor = contentColor,
        modifier = modifier,
    )
}

@PreviewLightDark
@Composable
private fun CategoryIconPreview() {
    BackupPreviewTheme {
        Row(
            modifier = Modifier
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            CategoryIcon(
                icon = SmsIcon,
                checked = true,
            )
            CategoryIcon(
                icon = SmsIcon,
                checked = false,
            )
        }
    }
}
