package app.grapheneos.backup.ui.common.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import app.grapheneos.backup.ui.core.PreviewPhoneLandscapeWindow
import app.grapheneos.backup.ui.core.PreviewPhoneWindow
import app.grapheneos.backup.ui.core.PreviewTabletLandscapeWindow
import app.grapheneos.backup.ui.navigation.WindowLayout
import app.grapheneos.backup.ui.navigation.WindowWidthClass
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.connect_step_cable_device
import app.grapheneos.backup.ui.resources.connect_title
import org.jetbrains.compose.resources.stringResource

private val PreviewPadding = PaddingValues(top = 72.dp, bottom = 16.dp)

private val PreviewPictureMinHeight = 208.dp

/**
 * The picture beside the text in an expanded window, above the details in one pane otherwise.
 * [contentPadding] pads the scrolling text, which keeps its place in [scrollState].
 */
@Composable
internal fun IllustratedPanes(
    layout: WindowLayout,
    contentPadding: PaddingValues,
    scrollState: ScrollState,
    heading: @Composable () -> Unit,
    details: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    picture: (@Composable () -> Unit)? = null,
    footer: @Composable () -> Unit = {},
    shortTopPadding: Dp = contentPadding.calculateTopPadding(),
    leadingHeight: Dp = 0.dp,
    leading: (@Composable () -> Unit)? = null,
) {
    val slots = TextSlots(
        contentPadding = contentPadding,
        shortTopPadding = shortTopPadding,
        leadingHeight = leadingHeight,
        leading = leading,
        heading = heading,
        details = details,
    )

    when {
        picture != null && layout.widthClass == WindowWidthClass.Expanded -> {
            TwoPanes(
                start = {
                    SidePicture(
                        picture = picture,
                    )
                },
                end = {
                    TextPane(
                        slots = slots,
                        scrollState = scrollState,
                        picture = null,
                        footer = footer,
                        modifier = Modifier
                            .heightOfRequiredContent(),
                    )
                },
                modifier = modifier,
                shortContentPadding = ShortTwoPanesPadding,
            )
        }

        layout.widthClass == WindowWidthClass.Medium -> {
            CenteredPane(
                slots = slots,
                scrollState = scrollState,
                picture = picture,
                footer = footer,
                modifier = modifier,
            )
        }

        else -> {
            TextPane(
                slots = slots,
                scrollState = scrollState,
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

/** The text scrolls above a footer that stays at the bottom of the pane. */
@Composable
private fun TextPane(
    slots: TextSlots,
    scrollState: ScrollState,
    picture: (@Composable () -> Unit)?,
    footer: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
    ) {
        FittedText(
            slots = slots,
            picture = picture,
            modifier = Modifier
                .weight(1f)
                .verticalScroll(state = scrollState),
        )
        footer()
    }
}

/** Everything together in the middle while it fits; past that the text scrolls above the footer. */
@Composable
private fun CenteredPane(
    slots: TextSlots,
    scrollState: ScrollState,
    picture: (@Composable () -> Unit)?,
    footer: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .widthIn(max = SinglePaneMaxWidth)
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        FittedText(
            slots = slots,
            picture = picture,
            modifier = Modifier
                .weight(
                    weight = 1f,
                    fill = false,
                )
                .heightOfAllContent()
                .verticalScroll(state = scrollState),
        )
        footer()
    }
}

@Composable
private fun FittedText(
    slots: TextSlots,
    picture: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier,
) {
    FittedColumn(
        contentPadding = slots.contentPadding,
        required = slots.heading,
        modifier = modifier,
        shortTopPadding = slots.shortTopPadding,
        leadingHeight = slots.leadingHeight,
        leading = slots.leading,
    ) {
        if (picture != null) {
            PictureSlot(
                picture = picture,
            )
        }

        slots.details()
    }
}

// The picture beside the text is as tall as the text pane, never taller.
@Composable
private fun SidePicture(
    picture: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .layout { measurable, constraints ->
                val placeable = measurable.measure(
                    constraints = constraints.copy(maxHeight = constraints.minHeight),
                )

                layout(width = placeable.width, height = placeable.height) {
                    placeable.placeRelative(x = 0, y = 0)
                }
            },
        propagateMinConstraints = true,
    ) {
        picture()
    }
}

@Composable
private fun PictureSlot(
    picture: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth(),
        propagateMinConstraints = true,
    ) {
        picture()
    }
}

@Immutable
private data class TextSlots(
    val contentPadding: PaddingValues,
    val shortTopPadding: Dp,
    val leadingHeight: Dp,
    val leading: (@Composable () -> Unit)?,
    val heading: @Composable () -> Unit,
    val details: @Composable () -> Unit,
)

// A pane as tall as its heading and footer need at the full margins, within its constraints.
private fun Modifier.heightOfRequiredContent(): Modifier {
    return heightWithin { width -> minIntrinsicHeight(width = width) }
}

// A scroll that wraps its content still hands the content its height, which FittedColumn needs.
private fun Modifier.heightOfAllContent(): Modifier {
    return heightWithin { width -> maxIntrinsicHeight(width = width) }
}

private fun Modifier.heightWithin(
    intrinsicHeight: IntrinsicMeasurable.(width: Int) -> Int,
): Modifier {
    return layout { measurable, constraints ->
        val fixedHeight = measurable.intrinsicHeight(constraints.maxWidth)
            .coerceIn(minimumValue = constraints.minHeight, maximumValue = constraints.maxHeight)
        val placeable = measurable.measure(
            constraints = constraints.copy(minHeight = fixedHeight, maxHeight = fixedHeight),
        )

        layout(width = placeable.width, height = placeable.height) {
            placeable.placeRelative(x = 0, y = 0)
        }
    }
}

@PreviewPhoneWindow
@Composable
private fun IllustratedPanesPreview() {
    PreviewIllustratedPanes(
        layout = WindowLayout(
            widthClass = WindowWidthClass.Compact,
            short = false,
        ),
    )
}

@PreviewTabletLandscapeWindow
@Composable
private fun IllustratedPanesExpandedPreview() {
    PreviewIllustratedPanes(
        layout = WindowLayout(
            widthClass = WindowWidthClass.Expanded,
            short = false,
        ),
    )
}

@PreviewPhoneLandscapeWindow
@Composable
private fun IllustratedPanesShortPreview() {
    PreviewIllustratedPanes(
        layout = WindowLayout(
            widthClass = WindowWidthClass.Expanded,
            short = true,
        ),
    )
}

@Composable
private fun PreviewIllustratedPanes(
    layout: WindowLayout,
    modifier: Modifier = Modifier,
) {
    BackupPreviewTheme(
        modifier = modifier,
    ) {
        IllustratedPanes(
            layout = layout,
            contentPadding = PreviewPadding,
            scrollState = rememberScrollState(),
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
            picture = {
                Pane(
                    modifier = Modifier
                        .heightIn(min = PreviewPictureMinHeight),
                ) {}
            },
        )
    }
}
