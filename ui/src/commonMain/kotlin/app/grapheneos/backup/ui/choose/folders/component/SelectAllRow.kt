package app.grapheneos.backup.ui.choose.folders.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.common.components.CheckboxListItem
import app.grapheneos.backup.ui.common.components.format.byteSizeOf
import app.grapheneos.backup.ui.common.components.format.byteSizeText
import app.grapheneos.backup.ui.common.components.format.formatCount
import app.grapheneos.backup.ui.common.components.isLargeFont
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.cd_state_partial
import app.grapheneos.backup.ui.resources.select_all
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SelectAllRow(
    selectedCount: Int,
    totalCount: Int,
    totalBytes: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val checkboxState = when (selectedCount) {
        0 -> ToggleableState.Off
        totalCount -> ToggleableState.On
        else -> ToggleableState.Indeterminate
    }
    val size = @Composable {
        Text(
            text = byteSizeText(
                size = byteSizeOf(bytes = totalBytes),
            ),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
    val largeFont = isLargeFont()
    val partialStateText = stringResource(
        Res.string.cd_state_partial,
        formatCount(count = selectedCount),
        formatCount(count = totalCount),
    )

    CheckboxListItem(
        checkboxState = checkboxState,
        onClick = onClick,
        modifier = modifier
            .semantics {
                // A screen reader says this instead of its own "partially checked".
                if (checkboxState == ToggleableState.Indeterminate) {
                    stateDescription = partialStateText
                }
            },
        // Beside the size, large text would have so little width that its words break in the middle.
        supportingContent = size.takeIf { largeFont },
        trailingContent = size.takeUnless { largeFont },
    ) {
        Text(
            text = stringResource(Res.string.select_all, formatCount(count = totalCount)),
            style = MaterialTheme.typography.titleSmall,
        )
    }
}

@PreviewLightDark
@Composable
private fun SelectAllRowPreview() {
    BackupPreviewTheme {
        Column(
            modifier = Modifier
                .padding(8.dp),
        ) {
            SelectAllRow(
                selectedCount = 5,
                totalCount = 7,
                totalBytes = 23_400_000_000,
                onClick = {},
            )
            SelectAllRow(
                selectedCount = 7,
                totalCount = 7,
                totalBytes = 23_400_000_000,
                onClick = {},
            )
        }
    }
}
