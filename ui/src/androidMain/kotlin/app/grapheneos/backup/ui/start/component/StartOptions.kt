package app.grapheneos.backup.ui.start.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.common.components.HexagonIcon
import app.grapheneos.backup.ui.common.components.keyboardFocusRing
import app.grapheneos.backup.ui.common.icons.ChevronRightIcon
import app.grapheneos.backup.ui.common.icons.ComputerIcon
import app.grapheneos.backup.ui.common.icons.SmartphoneIcon
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.start_opt_another_phone
import app.grapheneos.backup.ui.resources.start_opt_another_phone_sub
import app.grapheneos.backup.ui.resources.start_opt_computer
import app.grapheneos.backup.ui.resources.start_opt_computer_sub
import org.jetbrains.compose.resources.stringResource

private val OptionIconSize = 56.dp

/** The places the data can come from: another phone or a backup on a computer. */
@Composable
internal fun StartOptions(
    onPhoneClick: () -> Unit,
    onComputerClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        StartOption(
            title = stringResource(Res.string.start_opt_another_phone),
            supportingText = stringResource(Res.string.start_opt_another_phone_sub),
            icon = SmartphoneIcon,
            containerColor = colors.primaryContainer,
            contentColor = colors.onPrimaryContainer,
            onClick = onPhoneClick,
        )
        StartOption(
            title = stringResource(Res.string.start_opt_computer),
            supportingText = stringResource(Res.string.start_opt_computer_sub),
            icon = ComputerIcon,
            containerColor = colors.tertiaryContainer,
            contentColor = colors.onTertiaryContainer,
            onClick = onComputerClick,
        )
    }
}

@Composable
private fun StartOption(
    title: String,
    supportingText: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = MaterialTheme.shapes.extraLargeIncreased

    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .keyboardFocusRing(
                shape = shape,
            )
            .semantics { role = Role.Button },
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Row(
            modifier = Modifier
                .padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HexagonIcon(
                icon = icon,
                containerColor = containerColor,
                contentColor = contentColor,
                modifier = Modifier
                    .size(OptionIconSize),
            )

            Column(
                modifier = Modifier
                    .weight(1f),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLargeEmphasized,
                )
                Text(
                    text = supportingText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Icon(
                imageVector = ChevronRightIcon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun StartOptionsPreview() {
    BackupPreviewTheme {
        StartOptions(
            onPhoneClick = {},
            onComputerClick = {},
            modifier = Modifier
                .padding(24.dp),
        )
    }
}
