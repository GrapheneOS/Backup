package org.grapheneos.backup.ui.common.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

private const val GLYPH_SIZE_FRACTION = 0.45f

@Composable
internal fun HexagonIcon(
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = RoundedHexagon,
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize(),
            tint = containerColor,
        )
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize(GLYPH_SIZE_FRACTION),
            tint = contentColor,
        )
    }
}

/** The GrapheneOS icon container: a point-up hexagon with rounded corners in a 24 × 24 viewport. */
private val RoundedHexagon = ImageVector.Builder(
    name = "rounded_hexagon",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
).apply {
    path(
        fill = SolidColor(Color.Black),
    ) {
        moveTo(9.748f, 1.8f)
        quadTo(12f, 0.5f, 14.252f, 1.8f)
        lineTo(19.708f, 4.95f)
        quadTo(21.959f, 6.25f, 21.959f, 8.85f)
        verticalLineTo(15.15f)
        quadTo(21.959f, 17.75f, 19.708f, 19.05f)
        lineTo(14.252f, 22.2f)
        quadTo(12f, 23.5f, 9.748f, 22.2f)
        lineTo(4.292f, 19.05f)
        quadTo(2.041f, 17.75f, 2.041f, 15.15f)
        verticalLineTo(8.85f)
        quadTo(2.041f, 6.25f, 4.292f, 4.95f)
        close()
    }
}.build()
