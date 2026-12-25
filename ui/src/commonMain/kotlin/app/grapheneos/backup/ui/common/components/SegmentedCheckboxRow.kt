package app.grapheneos.backup.ui.common.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.choose_counting
import app.grapheneos.backup.ui.resources.msgs_attachments
import org.jetbrains.compose.resources.stringResource

// Lines the checkbox and the texts up with the icon and the text of a note under the list.
private val DefaultCheckboxPadding = PaddingValues(horizontal = 4.dp)

@Composable
internal fun SegmentedCheckboxRow(
    title: String,
    supportingText: String,
    checked: Boolean,
    shape: CornerBasedShape,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    checkboxPadding: PaddingValues = DefaultCheckboxPadding,
) {
    SegmentedListItem(
        onClick = { onCheckedChange(!checked) },
        shapes = segmentedListItemShapes(
            shape = shape,
        ),
        modifier = modifier
            .keyboardFocusRing(
                shape = shape,
            )
            .semantics {
                role = Role.Checkbox
                toggleableState = ToggleableState(checked)
            },
        enabled = enabled,
        leadingContent = {
            Checkbox(
                checked = checked,
                onCheckedChange = null,
                modifier = Modifier
                    .padding(
                        paddingValues = checkboxPadding,
                    ),
                enabled = enabled,
            )
        },
        supportingContent = {
            Text(
                text = supportingText,
            )
        },
        verticalAlignment = Alignment.CenterVertically,
        colors = segmentedListItemColors(),
    ) {
        Text(
            text = title,
        )
    }
}

@PreviewLightDark
@Composable
private fun SegmentedCheckboxRowPreview() {
    BackupPreviewTheme {
        Column(
            modifier = Modifier
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
        ) {
            SegmentedCheckboxRow(
                title = stringResource(Res.string.msgs_attachments),
                supportingText = stringResource(Res.string.choose_counting),
                checked = true,
                shape = segmentedListItemShape(
                    index = 0,
                    count = 2,
                ),
                onCheckedChange = {},
            )
            SegmentedCheckboxRow(
                title = stringResource(Res.string.msgs_attachments),
                supportingText = stringResource(Res.string.choose_counting),
                checked = false,
                shape = segmentedListItemShape(
                    index = 1,
                    count = 2,
                ),
                onCheckedChange = {},
                enabled = false,
            )
        }
    }
}
