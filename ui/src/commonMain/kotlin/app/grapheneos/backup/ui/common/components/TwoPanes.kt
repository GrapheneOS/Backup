package app.grapheneos.backup.ui.common.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.MultiContentMeasurePolicy
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import app.grapheneos.backup.ui.core.PreviewTabletLandscapeWindow

private val TwoPaneMaxWidth = 1200.dp

private val TwoPanesSpacing = 24.dp

internal val TwoPanesPadding = PaddingValues(all = 24.dp)

// Large text in a short window needs the height of the vertical margins.
internal val ShortTwoPanesPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp)

// The end pane may grow into [shortContentPadding]; the start pane is at least as tall.
@Composable
internal fun TwoPanes(
    start: @Composable () -> Unit,
    end: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = TwoPanesPadding,
    shortContentPadding: PaddingValues = contentPadding,
) {
    val measurePolicy = remember(
        key1 = contentPadding,
        key2 = shortContentPadding,
    ) {
        TwoPanesMeasurePolicy(
            contentPadding = contentPadding,
            shortContentPadding = shortContentPadding,
        )
    }

    Layout(
        contents = listOf(
            {
                PaneSlot(
                    content = start,
                )
            },
            {
                PaneSlot(
                    content = end,
                )
            },
        ),
        modifier = modifier
            .widthIn(max = TwoPaneMaxWidth)
            .fillMaxSize(),
        measurePolicy = measurePolicy,
    )
}

@Composable
private fun PaneSlot(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier,
        propagateMinConstraints = true,
    ) {
        content()
    }
}

private class TwoPanesMeasurePolicy(
    private val contentPadding: PaddingValues,
    private val shortContentPadding: PaddingValues,
) : MultiContentMeasurePolicy {

    override fun MeasureScope.measure(
        measurables: List<List<Measurable>>,
        constraints: Constraints,
    ): MeasureResult {
        val (start, end) = measurables
        val startPadding = contentPadding.calculateStartPadding(layoutDirection).roundToPx()
        val endPadding = contentPadding.calculateEndPadding(layoutDirection).roundToPx()
        val spacing = TwoPanesSpacing.roundToPx()
        val paneWidth = ((constraints.maxWidth - startPadding - endPadding - spacing) / 2)
            .coerceAtLeast(0)
        val maxHeight = (constraints.maxHeight - verticalPx(padding = shortContentPadding))
            .coerceAtLeast(0)
        val minHeight = (constraints.maxHeight - verticalPx(padding = contentPadding))
            .coerceIn(minimumValue = 0, maximumValue = maxHeight)
        val endPane = end.single().measure(
            constraints = Constraints(
                minWidth = paneWidth,
                maxWidth = paneWidth,
                minHeight = minHeight,
                maxHeight = maxHeight,
            ),
        )
        val startPane = start.single().measure(
            constraints = Constraints(
                minWidth = paneWidth,
                maxWidth = paneWidth,
                minHeight = endPane.height,
                maxHeight = maxHeight.coerceAtLeast(endPane.height),
            ),
        )

        val top = shortContentPadding.calculateTopPadding().roundToPx()

        return layout(width = constraints.maxWidth, height = constraints.maxHeight) {
            startPane.placeRelative(
                x = startPadding,
                y = top + (maxHeight - startPane.height) / 2,
            )
            endPane.placeRelative(
                x = startPadding + paneWidth + spacing,
                y = top + (maxHeight - endPane.height) / 2,
            )
        }
    }
}

private fun Density.verticalPx(padding: PaddingValues): Int {
    return (padding.calculateTopPadding() + padding.calculateBottomPadding()).roundToPx()
}

@PreviewTabletLandscapeWindow
@Composable
private fun TwoPanesPreview() {
    BackupPreviewTheme {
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
