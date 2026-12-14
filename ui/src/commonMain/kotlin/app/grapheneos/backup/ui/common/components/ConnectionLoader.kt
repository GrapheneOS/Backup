package app.grapheneos.backup.ui.common.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.InfiniteRepeatableSpec
import androidx.compose.animation.core.InfiniteTransition
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.StartOffsetType
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val NODE_COUNT = 6
private const val NODE_MIN_SCALE = 0.55f
private const val NODE_PULSE_STAGGER_MS = 200

private const val STROKE_WIDTH_FRACTION = 0.025f
private const val STUB_LENGTH_FRACTION = 0.2f

private const val CONTAINED_MARK_FRACTION = 0.66f
private const val CONTAINED_RING_RADIUS_FRACTION = 0.25f
private const val CONTAINED_NODE_RADIUS_FRACTION = 0.06f

private const val SMALL_RING_RADIUS_FRACTION = 0.3f
private const val SMALL_NODE_RADIUS_FRACTION = 0.09f

private val ContainedMarkSize = 112.dp
private val SmallMarkSize = 28.dp

private val NodeDirections = List(NODE_COUNT) { index ->
    val angle = 2 * PI * index / NODE_COUNT - PI / 2
    Offset(x = cos(angle).toFloat(), y = sin(angle).toFloat())
}

private val ContainedRotationSpec: InfiniteRepeatableSpec<Float> = infiniteRepeatable(
    animation = tween(durationMillis = 9000, easing = LinearEasing),
)

private val SmallRotationSpec: InfiniteRepeatableSpec<Float> = infiniteRepeatable(
    animation = tween(durationMillis = 2400, easing = LinearEasing),
)

private val NodePulseAnimation: TweenSpec<Float> = tween(
    durationMillis = 600,
    easing = FastOutSlowInEasing,
)

private val BondsEasing = CubicBezierEasing(a = 0.2f, b = 0f, c = 0f, d = 1f)

// The cycle starts and ends with the bonds hidden, the still frame that reduced motion shows.
private val BondsAnimationSpec: InfiniteRepeatableSpec<Float> = infiniteRepeatable(
    animation = keyframes {
        durationMillis = 3200
        0f at 400 using BondsEasing
        1f at 1300
        1f at 2000 using BondsEasing
        0f at 2900
    },
)

@Composable
internal fun ConnectionLoader(
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(
        label = "Connection",
    )
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = SmallRotationSpec,
        label = "Rotation",
    )
    val scales = transition.animateNodeScales()
    val color = MaterialTheme.colorScheme.primary

    // TODO(design): frames b.2 and h2.1 draw the small loader with bonds; the motion spec gives it
    //  six dots only, which this follows.
    Canvas(
        modifier = modifier
            .size(SmallMarkSize),
    ) {
        rotate(degrees = rotation) {
            drawMolecule(
                color = color,
                ringRadiusFraction = SMALL_RING_RADIUS_FRACTION,
                nodeRadiusFraction = SMALL_NODE_RADIUS_FRACTION,
                bonds = 0f,
                scale = { index -> scales[index].value },
            )
        }
    }
}

@Composable
internal fun ContainedConnectionLoader(
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(
        label = "Connection",
    )
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = ContainedRotationSpec,
        label = "Rotation",
    )
    val bonds by transition.animateFloat(
        initialValue = 0f,
        targetValue = 0f,
        animationSpec = BondsAnimationSpec,
        label = "Bonds",
    )
    val scales = transition.animateNodeScales()
    val colors = MaterialTheme.colorScheme

    Box(
        modifier = modifier
            .size(ContainedMarkSize)
            .background(color = colors.primaryContainer, shape = CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize(CONTAINED_MARK_FRACTION),
        ) {
            rotate(degrees = rotation) {
                drawMolecule(
                    color = colors.onPrimaryContainer,
                    ringRadiusFraction = CONTAINED_RING_RADIUS_FRACTION,
                    nodeRadiusFraction = CONTAINED_NODE_RADIUS_FRACTION,
                    bonds = bonds,
                    scale = { index -> scales[index].value },
                )
            }
        }
    }
}

@Composable
private fun InfiniteTransition.animateNodeScales(): List<State<Float>> {
    return List(NODE_COUNT) { index ->
        animateFloat(
            initialValue = NODE_MIN_SCALE,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = NodePulseAnimation,
                repeatMode = RepeatMode.Reverse,
                // Fast-forwarded, so the stagger is a phase and no node waits small at the start.
                initialStartOffset = StartOffset(
                    offsetMillis = index * NODE_PULSE_STAGGER_MS,
                    offsetType = StartOffsetType.FastForward,
                ),
            ),
            label = "Node",
        )
    }
}

/** [bonds] is the drawn share of each bond and outward stub: none at 0, all at 1. */
private fun DrawScope.drawMolecule(
    color: Color,
    ringRadiusFraction: Float,
    nodeRadiusFraction: Float,
    bonds: Float,
    scale: (index: Int) -> Float,
) {
    val radius = size.minDimension * ringRadiusFraction
    val nodeRadius = size.minDimension * nodeRadiusFraction
    val strokeWidth = size.minDimension * STROKE_WIDTH_FRACTION
    val stubLength = size.minDimension * STUB_LENGTH_FRACTION

    NodeDirections.forEachIndexed { index, direction ->
        val node = center + direction * radius

        if (bonds > 0f) {
            val next = center + NodeDirections[(index + 1) % NODE_COUNT] * radius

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

@PreviewLightDark
@Composable
private fun ConnectionLoaderPreview() {
    BackupPreviewTheme {
        Row(
            modifier = Modifier
                .padding(24.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ConnectionLoader()
            ContainedConnectionLoader()
        }
    }
}
