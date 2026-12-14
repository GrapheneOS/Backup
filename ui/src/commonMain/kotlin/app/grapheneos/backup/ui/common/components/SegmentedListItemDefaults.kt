package app.grapheneos.backup.ui.common.components

import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Shape

/** A disabled item keeps a trace of its container, so the group still reads as one. */
private const val DISABLED_CONTAINER_ALPHA = 0.38f

@Composable
internal fun segmentedListItemShapes(
    index: Int,
    count: Int,
): ListItemShapes {
    val outer = MaterialTheme.shapes.largeIncreased
    val inner = MaterialTheme.shapes.extraSmall.topStart

    val shape = when {
        count <= 1 -> outer
        index == 0 -> outer.copy(bottomEnd = inner, bottomStart = inner)
        index == count - 1 -> outer.copy(topStart = inner, topEnd = inner)
        else -> MaterialTheme.shapes.extraSmall
    }

    return segmentShapes(shape = shape)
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
