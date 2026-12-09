package app.grapheneos.backup.ui.common.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.core.BackupPreviewTheme

private val TwoPaneMaxWidth = 1200.dp

private val PreviewWindowSize = DpSize(width = 1280.dp, height = 800.dp)

@Composable
internal fun TwoPanes(
    start: @Composable () -> Unit,
    end: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .widthIn(max = TwoPaneMaxWidth)
            .fillMaxSize()
            .padding(24.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            propagateMinConstraints = true,
        ) {
            start()
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            propagateMinConstraints = true,
        ) {
            end()
        }
    }
}

@PreviewLightDark
@Composable
private fun TwoPanesPreview() {
    BackupPreviewTheme(
        modifier = Modifier
            .size(PreviewWindowSize),
    ) {
        TwoPanes(
            start = {
                Pane {}
            },
            end = {
                Pane {}
            },
        )
    }
}
