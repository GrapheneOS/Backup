package app.grapheneos.backup.ui.common.components

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.MultiContentMeasurePolicy
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.common.icons.UsbIcon
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.connect_step_cable_device
import app.grapheneos.backup.ui.resources.connect_title
import org.jetbrains.compose.resources.stringResource

private val FittedColumnSpacing = 16.dp

private val PreviewLeadingSize = 64.dp

// Content of a fixed-height scroll: [leading], then the top margin, give way to [required].
@Composable
internal fun FittedColumn(
    contentPadding: PaddingValues,
    required: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    shortTopPadding: Dp = contentPadding.calculateTopPadding(),
    verticalAlignment: Alignment.Vertical = Alignment.Top,
    leadingHeight: Dp = 0.dp,
    leading: (@Composable () -> Unit)? = null,
    rest: @Composable () -> Unit = {},
) {
    val hasLeading = leading != null
    val measurePolicy = remember(
        keys = arrayOf(
            contentPadding,
            shortTopPadding,
            verticalAlignment,
            leadingHeight,
            hasLeading,
        ),
    ) {
        FittedColumnMeasurePolicy(
            contentPadding = contentPadding,
            shortTopPadding = shortTopPadding,
            verticalAlignment = verticalAlignment,
            leadingHeight = leadingHeight,
            hasLeading = hasLeading,
        )
    }

    Layout(
        contents = listOf(
            {
                LeadingGate(
                    leading = leading,
                )
            },
            required,
            rest,
        ),
        modifier = modifier,
        measurePolicy = measurePolicy,
    )
}

// Composes the leading content only when the measure pass gives it room.
@Composable
private fun LeadingGate(
    leading: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier,
    ) {
        if (leading != null && constraints.maxHeight > 0) {
            leading()
        }
    }
}

// The intrinsic sizes never ask the leading gate, which can't answer them.
private class FittedColumnMeasurePolicy(
    private val contentPadding: PaddingValues,
    private val shortTopPadding: Dp,
    private val verticalAlignment: Alignment.Vertical,
    private val leadingHeight: Dp,
    private val hasLeading: Boolean,
) : MultiContentMeasurePolicy {

    override fun MeasureScope.measure(
        measurables: List<List<Measurable>>,
        constraints: Constraints,
    ): MeasureResult {
        val (gate, required, rest) = measurables
        val spacing = FittedColumnSpacing.roundToPx()
        val horizontal = horizontalPx(padding = contentPadding, layoutDirection = layoutDirection)
        val slot = Constraints(maxWidth = (constraints.maxWidth - horizontal).coerceAtLeast(0))
        val requiredPlaceables = required.map { it.measure(constraints = slot) }
        val restPlaceables = rest.map { it.measure(constraints = slot) }
        val requiredHeight = requiredPlaceables.stackedHeight(spacing = spacing)
        val room = constraints.minHeight - requiredHeight
        val top = contentPadding.calculateTopPadding().roundToPx()
        val leadingPx = leadingHeight.roundToPx()
        // Each choice counts the full top margin, so dropping the leading content can't flip it back.
        val showsLeading = hasLeading && room >= top + leadingPx + spacing
        val paddingTop = when {
            room >= top -> top
            else -> shortTopPadding.roundToPx()
        }
        val gatePlaceable = gate.single().measure(
            constraints = slot.copy(
                maxHeight = when {
                    showsLeading -> leadingPx
                    else -> 0
                },
            ),
        )
        val placeables = when {
            showsLeading -> listOf(gatePlaceable) + requiredPlaceables + restPlaceables
            else -> requiredPlaceables + restPlaceables
        }
        val contentHeight = paddingTop +
            placeables.stackedHeight(spacing = spacing) +
            contentPadding.calculateBottomPadding().roundToPx()
        val contentWidth = (placeables.maxOfOrNull { it.width } ?: 0) + horizontal
        val height = constraints.constrainHeight(contentHeight.coerceAtLeast(constraints.minHeight))
        val start = contentPadding.calculateStartPadding(layoutDirection).roundToPx()

        return layout(width = constraints.constrainWidth(contentWidth), height = height) {
            var y = paddingTop + verticalAlignment.align(size = contentHeight, space = height)

            if (!showsLeading) {
                gatePlaceable.placeRelative(x = start, y = 0)
            }

            placeables.forEach { placeable ->
                placeable.placeRelative(x = start, y = y)
                y += placeable.height + spacing
            }
        }
    }

    // What has to show without scrolling: the top margin and the required content.
    override fun IntrinsicMeasureScope.minIntrinsicHeight(
        measurables: List<List<IntrinsicMeasurable>>,
        width: Int,
    ): Int {
        val (_, required) = measurables
        val slotWidth = slotWidth(width = width)

        return contentPadding.calculateTopPadding().roundToPx() +
            required.stackedHeight(spacing = FittedColumnSpacing.roundToPx()) {
                it.minIntrinsicHeight(width = slotWidth)
            }
    }

    override fun IntrinsicMeasureScope.maxIntrinsicHeight(
        measurables: List<List<IntrinsicMeasurable>>,
        width: Int,
    ): Int {
        val (_, required, rest) = measurables
        val spacing = FittedColumnSpacing.roundToPx()
        val slotWidth = slotWidth(width = width)
        val leading = when {
            hasLeading -> leadingHeight.roundToPx() + spacing
            else -> 0
        }
        val children = (required + rest).stackedHeight(spacing = spacing) {
            it.maxIntrinsicHeight(width = slotWidth)
        }

        return contentPadding.calculateTopPadding().roundToPx() +
            leading +
            children +
            contentPadding.calculateBottomPadding().roundToPx()
    }

    override fun IntrinsicMeasureScope.minIntrinsicWidth(
        measurables: List<List<IntrinsicMeasurable>>,
        height: Int,
    ): Int {
        val (_, required, rest) = measurables

        val widest = (required + rest).maxOfOrNull {
            it.minIntrinsicWidth(height = Constraints.Infinity)
        }

        return horizontalPx(padding = contentPadding, layoutDirection = layoutDirection) +
            (widest ?: 0)
    }

    override fun IntrinsicMeasureScope.maxIntrinsicWidth(
        measurables: List<List<IntrinsicMeasurable>>,
        height: Int,
    ): Int {
        val (_, required, rest) = measurables

        val widest = (required + rest).maxOfOrNull {
            it.maxIntrinsicWidth(height = Constraints.Infinity)
        }

        return horizontalPx(padding = contentPadding, layoutDirection = layoutDirection) +
            (widest ?: 0)
    }

    private fun IntrinsicMeasureScope.slotWidth(width: Int): Int {
        return when (width) {
            Constraints.Infinity -> width
            else -> {
                (width - horizontalPx(padding = contentPadding, layoutDirection = layoutDirection))
                    .coerceAtLeast(0)
            }
        }
    }
}

private fun Density.horizontalPx(padding: PaddingValues, layoutDirection: LayoutDirection): Int {
    val start = padding.calculateStartPadding(layoutDirection)
    val end = padding.calculateEndPadding(layoutDirection)

    return (start + end).roundToPx()
}

private fun List<Placeable>.stackedHeight(spacing: Int): Int {
    return sumOf { it.height } + spacing * (size - 1).coerceAtLeast(0)
}

private fun List<IntrinsicMeasurable>.stackedHeight(
    spacing: Int,
    height: (IntrinsicMeasurable) -> Int,
): Int {
    return sumOf(height) + spacing * (size - 1).coerceAtLeast(0)
}

@PreviewLightDark
@Composable
private fun FittedColumnPreview() {
    BackupPreviewTheme {
        FittedColumn(
            contentPadding = PaddingValues(all = 24.dp),
            required = {
                Text(
                    text = stringResource(Res.string.connect_title),
                    style = MaterialTheme.typography.headlineLargeEmphasized,
                )
            },
            modifier = Modifier
                .verticalScroll(state = rememberScrollState()),
            leadingHeight = PreviewLeadingSize,
            leading = {
                HexagonIcon(
                    icon = UsbIcon,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier
                        .size(PreviewLeadingSize),
                )
            },
            rest = {
                Text(
                    text = stringResource(Res.string.connect_step_cable_device),
                )
            },
        )
    }
}
