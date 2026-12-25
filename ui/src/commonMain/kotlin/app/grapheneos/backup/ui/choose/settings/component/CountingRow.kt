package app.grapheneos.backup.ui.choose.settings.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.common.components.WaitingStatus
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.choose_counting
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay

// Counting can end just after the screen opens. Without the delay the loader would flash, and a
// screen reader would announce it.
internal val LOADER_DELAY = 500.milliseconds

// The height of one group with its two lines of text.
private val RowMinHeight = 72.dp

@Composable
internal fun CountingRow(
    modifier: Modifier = Modifier,
) {
    var loaderVisible by remember { mutableStateOf(false) }

    LaunchedEffect(
        key1 = Unit,
    ) {
        delay(LOADER_DELAY)
        loaderVisible = true
    }

    CountingCard(
        loaderVisible = loaderVisible,
        modifier = modifier,
    )
}

@Composable
private fun CountingCard(
    loaderVisible: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .heightIn(min = RowMinHeight),
        shape = MaterialTheme.shapes.largeIncreased,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Box(
            modifier = Modifier
                .padding(
                    horizontal = 20.dp,
                    vertical = 16.dp,
                ),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (loaderVisible) {
                WaitingStatus(
                    label = Res.string.choose_counting,
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun CountingCardPreview() {
    BackupPreviewTheme {
        CountingCard(
            loaderVisible = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
        )
    }
}
