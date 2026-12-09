package app.grapheneos.backup.ui.common.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.connect_status_searching
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private val IconSlotSize = 24.dp

@Composable
internal fun WaitingStatus(
    label: StringResource,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // A 24dp slot lets callers align the loader with their icons; the 28dp loader overflows it.
        Box(
            modifier = Modifier
                .size(IconSlotSize),
            contentAlignment = Alignment.Center,
        ) {
            ConnectionLoader(
                modifier = Modifier
                    .wrapContentSize(unbounded = true),
            )
        }
        Text(
            text = stringResource(label),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@PreviewLightDark
@Composable
private fun WaitingStatusPreview() {
    BackupPreviewTheme {
        WaitingStatus(
            label = Res.string.connect_status_searching,
            modifier = Modifier
                .padding(24.dp),
        )
    }
}
