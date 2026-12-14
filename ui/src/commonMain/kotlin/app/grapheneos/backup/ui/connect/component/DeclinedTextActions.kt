package app.grapheneos.backup.ui.connect.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.common.components.keyboardFocusRing
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.action_close
import app.grapheneos.backup.ui.resources.p_access_check_cable
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

// The whole touch target rather than a 40dp container, so the focus ring keeps its offset.
internal val SmallActionHeight = 48.dp

@Composable
internal fun DeclinedTextActions(
    onCloseClick: () -> Unit,
    onCheckCableClick: () -> Unit,
    alignment: Alignment.Horizontal,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(
            space = 8.dp,
            alignment = alignment,
        ),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        DeclinedTextAction(
            label = Res.string.action_close,
            onClick = onCloseClick,
        )
        DeclinedTextAction(
            label = Res.string.p_access_check_cable,
            onClick = onCheckCableClick,
        )
    }
}

@Composable
private fun DeclinedTextAction(
    label: StringResource,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TextButton(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = SmallActionHeight)
            .keyboardFocusRing(
                shape = CircleShape,
            ),
    ) {
        Text(
            text = stringResource(label),
        )
    }
}

@PreviewLightDark
@Composable
private fun DeclinedTextActionsPreview() {
    BackupPreviewTheme {
        DeclinedTextActions(
            onCloseClick = {},
            onCheckCableClick = {},
            alignment = Alignment.Start,
        )
    }
}
