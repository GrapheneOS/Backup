package app.grapheneos.backup.ui.common.components

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Shape

/** A disabled item keeps a trace of its container, so the group still reads as one. */
private const val DISABLED_CONTAINER_ALPHA = 0.38f

@Composable
internal fun segmentedListItemShapes(
    index: Int,
    count: Int,
): ListItemShapes {
    return listItemShapes(
        shape = segmentedListItemShape(
            index = index,
            count = count,
        ),
    )
}

@Composable
@ReadOnlyComposable
internal fun segmentedListItemShape(
    index: Int,
    count: Int,
): CornerBasedShape {
    val outer = MaterialTheme.shapes.largeIncreased
    val inner = MaterialTheme.shapes.extraSmall.topStart

    return when {
        count <= 1 -> outer
        index == 0 -> outer.copy(bottomEnd = inner, bottomStart = inner)
        index == count - 1 -> outer.copy(topStart = inner, topEnd = inner)
        else -> MaterialTheme.shapes.extraSmall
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

// Material gives a pressed or selected item another shape, which would no longer match its neighbours
// and its focus ring.
internal fun listItemShapes(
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
