package app.grapheneos.backup.ui.common.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.InfiniteRepeatableSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp

private const val NODE_MIN_SCALE = 0.55f
private const val NODE_PULSE_STAGGER_MS = 200

private const val CONTAINED_MARK_FRACTION = 0.66f
private const val CONTAINED_RING_RADIUS_FRACTION = 0.25f
private const val SMALL_RING_RADIUS_FRACTION = 0.3f
private const val CONTAINED_NODE_RADIUS_FRACTION = 0.06f
private const val SMALL_NODE_RADIUS_FRACTION = 0.09f

private val ContainedMarkSize = 112.dp
private val SmallMarkSize = 28.dp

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
    contained: Boolean = false,
) {
    // The scale is 0 when the system turns animations off.
    val reduced = rememberCoroutineScope().coroutineContext[MotionDurationScale]?.scaleFactor == 0f
    val animation = when {
        reduced -> null

        else -> {
            rememberInfiniteTransition(
                label = "Connection",
            )
        }
    }
    val rotation = animation?.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = when {
            contained -> ContainedRotationSpec
            else -> SmallRotationSpec
        },
        label = "Rotation",
    )
    // TODO(design): frames b.2 and h2.1 draw the small loader with bonds; the motion spec gives it
    //  six dots only, which this follows.
    val bonds = when {
        contained -> {
            animation?.animateFloat(
                initialValue = 0f,
                targetValue = 0f,
                animationSpec = BondsAnimationSpec,
                label = "Bonds",
            )
        }

        else -> null
    }
    val scales = List(MOLECULE_NODE_COUNT) { index ->
        animation?.animateFloat(
            initialValue = 1f,
            targetValue = NODE_MIN_SCALE,
            animationSpec = infiniteRepeatable(
                animation = NodePulseAnimation,
                repeatMode = RepeatMode.Reverse,
                initialStartOffset = StartOffset(index * NODE_PULSE_STAGGER_MS),
            ),
            label = "Node",
        )
    }

    ConnectionMark(
        contained = contained,
        rotation = { rotation?.value ?: 0f },
        bonds = { bonds?.value ?: 0f },
        scale = { index -> scales[index]?.value ?: 1f },
        modifier = modifier,
    )
}

@Composable
private fun ConnectionMark(
    contained: Boolean,
    rotation: () -> Float,
    bonds: () -> Float,
    scale: (index: Int) -> Float,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val color = when {
        contained -> colors.onPrimaryContainer
        else -> colors.primary
    }
    val markSize = when {
        contained -> ContainedMarkSize
        else -> SmallMarkSize
    }
    val canvasFraction = when {
        contained -> CONTAINED_MARK_FRACTION
        else -> 1f
    }

    Box(
        modifier = modifier
            .size(markSize)
            .then(
                when {
                    contained -> {
                        Modifier
                            .background(color = colors.primaryContainer, shape = CircleShape)
                    }

                    else -> Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize(canvasFraction),
        ) {
            drawConnectionMark(
                contained = contained,
                color = color,
                rotation = rotation(),
                bonds = bonds(),
                scale = scale,
            )
        }
    }
}

private fun DrawScope.drawConnectionMark(
    contained: Boolean,
    color: Color,
    rotation: Float,
    bonds: Float,
    scale: (index: Int) -> Float,
) {
    rotate(degrees = rotation) {
        drawMolecule(
            color = color,
            ringRadiusFraction = when {
                contained -> CONTAINED_RING_RADIUS_FRACTION
                else -> SMALL_RING_RADIUS_FRACTION
            },
            nodeRadiusFraction = when {
                contained -> CONTAINED_NODE_RADIUS_FRACTION
                else -> SMALL_NODE_RADIUS_FRACTION
            },
            bonds = bonds,
            scale = scale,
        )
    }
}
