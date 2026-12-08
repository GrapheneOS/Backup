package app.grapheneos.backup.ui.common.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.common.icons.RefreshIcon
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.action_continue
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private val PrimaryActionMinHeight = 56.dp

@Composable
internal fun PrimaryAction(
    label: StringResource,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = PrimaryActionMinHeight),
        enabled = enabled,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
            )
            Spacer(
                modifier = Modifier
                    .width(8.dp),
            )
        }

        Text(
            text = stringResource(label),
        )
    }
}

@PreviewLightDark
@Composable
private fun PrimaryActionPreview() {
    BackupPreviewTheme {
        PrimaryAction(
            label = Res.string.action_continue,
            onClick = {},
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            icon = RefreshIcon,
        )
    }
}

@PreviewLightDark
@Composable
private fun PrimaryActionDisabledPreview() {
    BackupPreviewTheme {
        PrimaryAction(
            label = Res.string.action_continue,
            onClick = {},
            modifier = Modifier
                .padding(24.dp),
            enabled = false,
        )
    }
}
