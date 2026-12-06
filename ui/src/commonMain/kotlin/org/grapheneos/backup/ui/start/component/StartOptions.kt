package org.grapheneos.backup.ui.start.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.grapheneos.backup.ui.common.components.HexagonIcon
import org.grapheneos.backup.ui.common.components.keyboardFocusRing
import org.grapheneos.backup.ui.common.icons.ChevronRightIcon
import org.grapheneos.backup.ui.common.icons.ComputerIcon
import org.grapheneos.backup.ui.common.icons.SmartphoneIcon
import org.grapheneos.backup.ui.resources.Res
import org.grapheneos.backup.ui.resources.start_opt_computer
import org.grapheneos.backup.ui.resources.start_opt_computer_sub
import org.grapheneos.backup.ui.resources.start_opt_old_phone
import org.grapheneos.backup.ui.resources.start_opt_old_phone_sub
import org.jetbrains.compose.resources.stringResource

private val OptionCornerRadius = 32.dp
private val OptionIconSize = 56.dp

private val OptionShape = RoundedCornerShape(size = OptionCornerRadius)

@Composable
internal fun StartOptions(
    onOldPhoneClick: () -> Unit,
    onComputerClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        StartOption(
            title = stringResource(Res.string.start_opt_old_phone),
            supportingText = stringResource(Res.string.start_opt_old_phone_sub),
            icon = SmartphoneIcon,
            containerColor = colors.primaryContainer,
            contentColor = colors.onPrimaryContainer,
            onClick = onOldPhoneClick,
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
    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .keyboardFocusRing(
                cornerRadius = OptionCornerRadius,
            )
            .semantics { role = Role.Button },
        shape = OptionShape,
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
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Medium,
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
