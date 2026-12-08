package app.grapheneos.backup.ui.common.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

private val SegmentedOuterCornerRadius = 20.dp
private val SegmentedInnerCornerRadius = 4.dp

/** A disabled item keeps a trace of its container, so the group still reads as one. */
private const val DISABLED_CONTAINER_ALPHA = 0.38f

private val SingleItemShapes = segmentShapes(
    shape = RoundedCornerShape(size = SegmentedOuterCornerRadius),
)

private val FirstItemShapes = segmentShapes(
    shape = RoundedCornerShape(
        topStart = SegmentedOuterCornerRadius,
        topEnd = SegmentedOuterCornerRadius,
        bottomEnd = SegmentedInnerCornerRadius,
        bottomStart = SegmentedInnerCornerRadius,
    ),
)

private val MiddleItemShapes = segmentShapes(
    shape = RoundedCornerShape(size = SegmentedInnerCornerRadius),
)

private val LastItemShapes = segmentShapes(
    shape = RoundedCornerShape(
        topStart = SegmentedInnerCornerRadius,
        topEnd = SegmentedInnerCornerRadius,
        bottomEnd = SegmentedOuterCornerRadius,
        bottomStart = SegmentedOuterCornerRadius,
    ),
)

internal fun segmentedListItemShapes(
    index: Int,
    count: Int,
): ListItemShapes {
    return when {
        count <= 1 -> SingleItemShapes
        index == 0 -> FirstItemShapes
        index == count - 1 -> LastItemShapes
        else -> MiddleItemShapes
    }
}

@Composable
internal fun segmentedListItemColors(): ListItemColors {
    val containerColor = MaterialTheme.colorScheme.surfaceContainer

    return ListItemDefaults.segmentedColors(
        containerColor = containerColor,
        disabledContainerColor = containerColor.copy(alpha = DISABLED_CONTAINER_ALPHA),
    )
}

// Every state keeps the segment's shape, so a selected or pressed item stays in its group.
private fun segmentShapes(
    shape: Shape,
): ListItemShapes {
    return ListItemShapes(
        shape = shape,
        selectedShape = shape,
        pressedShape = shape,
        focusedShape = shape,
        hoveredShape = shape,
        draggedShape = shape,
    )
}
