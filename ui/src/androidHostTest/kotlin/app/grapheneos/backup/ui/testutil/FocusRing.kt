package app.grapheneos.backup.ui.testutil

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.floor
import kotlin.math.roundToInt

// The middle of the ring's 3dp stroke, which starts 2dp outside the element.
private val RingMiddleOutset = 3.5.dp

internal enum class RingSide {
    Left,
    Top,
    Bottom,
}

// The pixel under the middle of the ring on [side] of the node, halfway along that side.
internal fun ComposeUiTest.ringPoint(node: SemanticsNodeInteraction, side: RingSide): IntOffset {
    val bounds = node.fetchSemanticsNode().boundsInRoot
    val outset = with(density) { RingMiddleOutset.toPx() }
    val centerX = bounds.center.x.roundToInt()
    val centerY = bounds.center.y.roundToInt()

    return when (side) {
        RingSide.Left -> IntOffset(x = floor(bounds.left - outset).toInt(), y = centerY)
        RingSide.Top -> IntOffset(x = centerX, y = floor(bounds.top - outset).toInt())
        RingSide.Bottom -> IntOffset(x = centerX, y = floor(bounds.bottom + outset).toInt())
    }
}

internal fun ComposeUiTest.pixelAt(point: IntOffset): Color {
    return onRoot().captureToImage().toPixelMap()[point.x, point.y]
}
