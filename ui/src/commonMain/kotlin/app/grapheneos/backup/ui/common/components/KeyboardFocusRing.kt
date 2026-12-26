package app.grapheneos.backup.ui.common.components

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex

private val FocusRingStrokeWidth = 3.dp
private val FocusRingOutset = 2.dp

/**
 * Draws a ring just outside the element while it is focused, as it is when reached with a keyboard
 * or a D-pad. The ring follows each corner of [shape], the shape of the element. [inset] is the
 * space on each side between this modifier's bounds and the element, as around the circle of an
 * icon button, whose touch area is larger than the circle.
 */
@Composable
internal fun Modifier.keyboardFocusRing(
    shape: CornerBasedShape,
    inset: Dp = 0.dp,
): Modifier {
    var focused by remember { mutableStateOf(false) }
    val color = MaterialTheme.colorScheme.secondary

    return this
        .onFocusChanged { focused = it.isFocused }
        // Neighbours closer than the ring, such as segmented list items, would draw over it.
        .zIndex(
            zIndex = when {
                focused -> 1f
                else -> 0f
            },
        )
        .drawBehind {
            if (focused) {
                val stroke = FocusRingStrokeWidth.toPx()

                drawPath(
                    path = Path().apply {
                        addRoundRect(
                            roundRect = ringRect(
                                shape = shape,
                                inset = inset.toPx(),
                                outset = FocusRingOutset.toPx() + stroke / 2,
                            ),
                        )
                    },
                    color = color,
                    style = Stroke(width = stroke),
                )
            }
        }
}

// Each corner keeps the radius of the element's corner plus the outset, so both curves stay parallel.
private fun DrawScope.ringRect(
    shape: CornerBasedShape,
    inset: Float,
    outset: Float,
): RoundRect {
    val elementSize = Size(width = size.width - 2 * inset, height = size.height - 2 * inset)
    val maxRadius = elementSize.minDimension / 2
    val corners = when (layoutDirection) {
        LayoutDirection.Ltr -> {
            listOf(shape.topStart, shape.topEnd, shape.bottomEnd, shape.bottomStart)
        }

        LayoutDirection.Rtl -> {
            listOf(shape.topEnd, shape.topStart, shape.bottomStart, shape.bottomEnd)
        }
    }
    val (topLeft, topRight, bottomRight, bottomLeft) = corners.map { corner ->
        corner.toPx(shapeSize = elementSize, density = this).coerceAtMost(maxRadius) + outset
    }

    return RoundRect(
        left = inset - outset,
        top = inset - outset,
        right = size.width - inset + outset,
        bottom = size.height - inset + outset,
        topLeftCornerRadius = CornerRadius(topLeft),
        topRightCornerRadius = CornerRadius(topRight),
        bottomRightCornerRadius = CornerRadius(bottomRight),
        bottomLeftCornerRadius = CornerRadius(bottomLeft),
    )
}
