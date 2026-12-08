package app.grapheneos.backup.ui.common.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal const val MOLECULE_NODE_COUNT = 6
private const val MOLECULE_STROKE_WIDTH_FRACTION = 0.025f
private const val STUB_LENGTH_FRACTION = 0.2f

private val NodeDirections = List(MOLECULE_NODE_COUNT) { index ->
    val angle = 2 * PI * index / MOLECULE_NODE_COUNT - PI / 2
    Offset(x = cos(angle).toFloat(), y = sin(angle).toFloat())
}

/** [bonds] is the drawn share of each bond and outward stub: none at 0, all at 1. */
internal fun DrawScope.drawMolecule(
    color: Color,
    ringRadiusFraction: Float,
    nodeRadiusFraction: Float,
    bonds: Float = 1f,
    scale: (index: Int) -> Float = { 1f },
) {
    val radius = size.minDimension * ringRadiusFraction
    val nodeRadius = size.minDimension * nodeRadiusFraction
    val strokeWidth = size.minDimension * MOLECULE_STROKE_WIDTH_FRACTION
    val stubLength = size.minDimension * STUB_LENGTH_FRACTION

    NodeDirections.forEachIndexed { index, direction ->
        val node = center + direction * radius

        if (bonds > 0f) {
            val next = center + NodeDirections[(index + 1) % MOLECULE_NODE_COUNT] * radius

            drawLine(
                color = color,
                start = node,
                end = node + (next - node) * bonds,
                strokeWidth = strokeWidth,
            )

            drawLine(
                color = color,
                start = node,
                end = node + direction * stubLength * bonds,
                strokeWidth = strokeWidth,
            )
        }

        drawCircle(
            color = color,
            radius = nodeRadius * scale(index),
            center = node,
        )
    }
}
