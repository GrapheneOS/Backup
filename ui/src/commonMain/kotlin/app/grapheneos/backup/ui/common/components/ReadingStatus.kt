package app.grapheneos.backup.ui.common.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.connect_reading_hint
import app.grapheneos.backup.ui.resources.connect_reading_title
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private val RegularPadding = PaddingValues(all = 24.dp)

// Both leave room for the title in a small window with large text.
private val CompactLoaderSize = 72.dp
private val CompactPadding = PaddingValues(all = 8.dp)

@Composable
internal fun ReadingStatus(
    title: StringResource,
    modifier: Modifier = Modifier,
    hint: StringResource? = null,
    compact: Boolean = false,
) {
    val loaderModifier = when {
        compact -> Modifier.size(CompactLoaderSize)
        else -> Modifier
    }
    val contentPadding = when {
        compact -> CompactPadding
        else -> RegularPadding
    }

    Column(
        modifier = modifier
            .widthIn(max = SinglePaneMaxWidth)
            .verticalScroll(rememberScrollState())
            .padding(paddingValues = contentPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // The loader joins the title, so screen readers read it as the status it stands for.
        Column(
            modifier = Modifier
                .semantics(mergeDescendants = true) {
                    heading()
                    liveRegion = LiveRegionMode.Polite
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ContainedConnectionLoader(
                modifier = loaderModifier,
            )
            Text(
                text = stringResource(title),
                style = MaterialTheme.typography.headlineMediumEmphasized,
                textAlign = TextAlign.Center,
            )
        }

        if (hint != null) {
            Text(
                text = stringResource(hint),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun ReadingStatusPreview() {
    BackupPreviewTheme {
        ReadingStatus(
            title = Res.string.connect_reading_title,
            hint = Res.string.connect_reading_hint,
        )
    }
}

@PreviewLightDark
@Composable
private fun ReadingStatusCompactPreview() {
    BackupPreviewTheme {
        ReadingStatus(
            title = Res.string.connect_reading_title,
            hint = Res.string.connect_reading_hint,
            compact = true,
        )
    }
}
