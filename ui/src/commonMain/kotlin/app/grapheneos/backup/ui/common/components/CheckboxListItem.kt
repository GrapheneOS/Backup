package app.grapheneos.backup.ui.common.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TriStateCheckbox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.common.icons.FolderIcon
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.choose_counting
import app.grapheneos.backup.ui.resources.msgs_attachments
import org.jetbrains.compose.resources.stringResource

private val ItemPadding = PaddingValues(
    horizontal = 12.dp,
    vertical = 10.dp,
)

/** An item of a plain list, unlike [SegmentedCheckboxRow], whose items have containers. */
@Composable
internal fun CheckboxListItem(
    checkboxState: ToggleableState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingContent: @Composable (() -> Unit)? = null,
    supportingContent: @Composable (() -> Unit)? = null,
    trailingContent: @Composable (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val shape = MaterialTheme.shapes.large

    ListItem(
        onClick = onClick,
        modifier = modifier
            .toggleableListItem(
                role = Role.Checkbox,
                state = checkboxState,
                shape = shape,
            ),
        leadingContent = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TriStateCheckbox(
                    state = checkboxState,
                    onClick = null,
                    modifier = Modifier
                        .padding(end = 12.dp),
                )

                if (leadingContent != null) {
                    Box(
                        modifier = Modifier
                            .padding(
                                start = 12.dp,
                                end = 4.dp,
                            ),
                    ) {
                        leadingContent()
                    }
                }
            }
        },
        trailingContent = trailingContent,
        supportingContent = supportingContent,
        verticalAlignment = Alignment.CenterVertically,
        shapes = listItemShapes(
            shape = shape,
        ),
        contentPadding = ItemPadding,
        content = content,
    )
}

@PreviewLightDark
@Composable
private fun CheckboxListItemPreview() {
    BackupPreviewTheme {
        Column(
            modifier = Modifier
                .padding(8.dp),
        ) {
            CheckboxListItem(
                checkboxState = ToggleableState.Indeterminate,
                onClick = {},
            ) {
                Text(
                    text = stringResource(Res.string.msgs_attachments),
                )
            }
            CheckboxListItem(
                checkboxState = ToggleableState.On,
                onClick = {},
                leadingContent = {
                    CircleIcon(
                        icon = FolderIcon,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                supportingContent = {
                    Text(
                        text = stringResource(Res.string.choose_counting),
                    )
                },
            ) {
                Text(
                    text = stringResource(Res.string.msgs_attachments),
                )
            }
        }
    }
}
