package app.grapheneos.backup.ui.common.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.common.icons.UsbIcon
import app.grapheneos.backup.ui.core.BackupPreviewTheme

internal val ProblemIconSize = 64.dp

@Composable
internal fun ProblemIcon(
    icon: ImageVector,
    modifier: Modifier = Modifier,
) {
    HexagonIcon(
        icon = icon,
        containerColor = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        modifier = modifier
            .size(ProblemIconSize),
    )
}

@PreviewLightDark
@Composable
private fun ProblemIconPreview() {
    BackupPreviewTheme {
        ProblemIcon(
            icon = UsbIcon,
        )
    }
}
