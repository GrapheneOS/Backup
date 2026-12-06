package org.grapheneos.backup.ui.common.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import org.grapheneos.backup.ui.core.BackupPreviewTheme

private val PaneCornerRadius = 32.dp
private val PreviewPaneSize = DpSize(width = 240.dp, height = 160.dp)

private val PaneShape = RoundedCornerShape(size = PaneCornerRadius)

/** A tonal pane without elevation. Its content sets its own padding. */
@Composable
internal fun Pane(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = PaneShape,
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
