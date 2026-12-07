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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.unit.dp

private val FocusRingStrokeWidth = 3.dp
private val FocusRingOutset = 2.dp

/**
 * Draws a ring just outside the element while it is focused, as it is when reached with a keyboard
 * or a D-pad. The ring rounds every corner like the top start corner of [shape], the shape of the
 * element.
 */
@Composable
internal fun Modifier.keyboardFocusRing(
    shape: CornerBasedShape,
): Modifier {
    var focused by remember { mutableStateOf(false) }
    val color = MaterialTheme.colorScheme.secondary

    return this
        .onFocusChanged { focused = it.isFocused }
        .drawBehind {
            if (focused) {
                val stroke = FocusRingStrokeWidth.toPx()
                val outset = FocusRingOutset.toPx() + stroke / 2
                val corner = shape.topStart.toPx(shapeSize = size, density = this)
                val radius = corner.coerceAtMost(size.minDimension / 2) + outset

                inset(-outset) {
                    drawRoundRect(
                        color = color,
                        cornerRadius = CornerRadius(radius),
                        style = Stroke(stroke),
                    )
                }
            }
        }
}
