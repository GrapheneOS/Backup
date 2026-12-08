package app.grapheneos.backup.ui.common.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.connect_step_cable_device
import app.grapheneos.backup.ui.resources.connect_title
import org.jetbrains.compose.resources.stringResource

private val CompactPictureMinHeight = 208.dp

private val PreviewWindowSize = DpSize(width = 412.dp, height = 880.dp)
private val PreviewExpandedWindowSize = DpSize(width = 1280.dp, height = 800.dp)
private val PreviewShortWindowSize = DpSize(width = 880.dp, height = 412.dp)

@Composable
internal fun IllustratedPanes(
    expanded: Boolean,
    short: Boolean,
    heading: @Composable () -> Unit,
    details: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    picture: (@Composable (Modifier) -> Unit)? = null,
    footer: @Composable () -> Unit = {},
    singlePaneTopPadding: Dp = 64.dp,
) {
    when {
        expanded && picture != null -> {
            TwoPanes(
                start = {
                    picture(
                        Modifier,
                    )
                },
                end = {
                    // A phone in landscape can't spare the room a tablet keeps above the heading.
                    val topPadding = when {
                        short -> 8.dp
                        else -> 56.dp
                    }

                    TextPane(
                        topPadding = topPadding,
                        heading = heading,
                        details = details,
                        picture = null,
                        footer = footer,
                    )
                },
                modifier = modifier,
            )
        }

        else -> {
            TextPane(
                topPadding = singlePaneTopPadding,
                heading = heading,
                details = details,
                picture = picture,
                footer = footer,
                modifier = modifier
                    .widthIn(max = SinglePaneMaxWidth)
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
            )
        }
    }
}

@Composable
private fun TextPane(
    topPadding: Dp,
    heading: @Composable () -> Unit,
    details: @Composable () -> Unit,
    picture: (@Composable (Modifier) -> Unit)?,
    footer: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(top = topPadding, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            heading()

            if (picture != null) {
                picture(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = CompactPictureMinHeight),
                )
            }

            details()
        }
        footer()
    }
}

@PreviewLightDark
@Composable
private fun IllustratedPanesPreview() {
    PreviewIllustratedPanes(
        windowSize = PreviewWindowSize,
        expanded = false,
        short = false,
    )
}

@PreviewLightDark
@Composable
private fun IllustratedPanesExpandedPreview() {
    PreviewIllustratedPanes(
        windowSize = PreviewExpandedWindowSize,
        expanded = true,
        short = false,
    )
}

@PreviewLightDark
@Composable
private fun IllustratedPanesShortPreview() {
    PreviewIllustratedPanes(
        windowSize = PreviewShortWindowSize,
        expanded = true,
        short = true,
    )
}

@Composable
private fun PreviewIllustratedPanes(
    windowSize: DpSize,
    expanded: Boolean,
    short: Boolean,
    modifier: Modifier = Modifier,
) {
    BackupPreviewTheme(
        modifier = modifier
            .size(windowSize),
    ) {
        IllustratedPanes(
            expanded = expanded,
            short = short,
            heading = {
                Text(
                    text = stringResource(Res.string.connect_title),
                    style = MaterialTheme.typography.headlineLargeEmphasized,
                )
            },
            details = {
                Text(
                    text = stringResource(Res.string.connect_step_cable_device),
                )
            },
            picture = { pictureModifier ->
                Pane(
                    modifier = pictureModifier,
                ) {}
            },
        )
    }
}
