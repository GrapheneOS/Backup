package app.grapheneos.backup.ui.common.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.common.icons.CloseIcon
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.cd_close
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun CloseButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier,
    ) {
        Icon(
            imageVector = CloseIcon,
            contentDescription = stringResource(Res.string.cd_close),
        )
    }
}

@PreviewLightDark
@Composable
private fun CloseButtonPreview() {
    BackupPreviewTheme {
        CloseButton(
            onClick = {},
            modifier = Modifier
                .padding(horizontal = 4.dp, vertical = 8.dp),
        )
    }
}
