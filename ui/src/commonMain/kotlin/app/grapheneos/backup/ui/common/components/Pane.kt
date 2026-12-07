package app.grapheneos.backup.ui.common.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.core.BackupPreviewTheme

private val PreviewPaneSize = DpSize(width = 240.dp, height = 160.dp)

/** A tonal pane without elevation. Its content sets its own padding. */
@Composable
internal fun Pane(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLargeIncreased,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        content = content,
    )
}

@PreviewLightDark
@Composable
private fun PanePreview() {
    BackupPreviewTheme {
        Pane(
            modifier = Modifier
                .padding(24.dp)
                .size(PreviewPaneSize),
        ) {}
    }
}
