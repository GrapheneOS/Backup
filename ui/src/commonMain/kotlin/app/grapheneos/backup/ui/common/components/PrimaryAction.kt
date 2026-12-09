package app.grapheneos.backup.ui.common.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.common.icons.RefreshIcon
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.action_continue
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private val PrimaryActionHeight = ButtonDefaults.MediumContainerHeight

// The whole touch target rather than a 40dp container, so the focus ring keeps its offset.
internal val SmallActionHeight = 48.dp

@Composable
internal fun PrimaryAction(
    label: StringResource,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = PrimaryActionHeight,
    icon: ImageVector? = null,
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = height)
            .keyboardFocusRing(
                shape = CircleShape,
            ),
        enabled = enabled,
        contentPadding = ButtonDefaults.contentPaddingFor(
            buttonHeight = height,
            hasStartIcon = icon != null,
        ),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier
                    .size(ButtonDefaults.iconSizeFor(buttonHeight = height)),
            )
            Spacer(
                modifier = Modifier
                    .width(ButtonDefaults.iconSpacingFor(buttonHeight = height)),
            )
        }

        Text(
            text = stringResource(label),
            style = ButtonDefaults.textStyleFor(
                buttonHeight = height,
            ),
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
