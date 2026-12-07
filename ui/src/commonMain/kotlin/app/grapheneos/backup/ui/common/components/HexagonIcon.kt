package app.grapheneos.backup.ui.common.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathData
import androidx.compose.ui.graphics.vector.toPath
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.common.icons.SmartphoneIcon
import app.grapheneos.backup.ui.core.BackupPreviewTheme

private const val GLYPH_SIZE_FRACTION = 0.45f
private const val HEXAGON_VIEWPORT_SIZE = 24f

private val PreviewHexagonIconSize = 56.dp

/** The GrapheneOS icon container: a point-up hexagon with rounded corners in a 24 × 24 viewport. */
private val HexagonPathNodes = PathData {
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

/** The hexagon, scaled from its viewport to the size of the element. */
private val HexagonShape = GenericShape { size, _ ->
    HexagonPathNodes.toPath(target = this)
    transform(
        matrix = Matrix().apply {
            scale(
                x = size.width / HEXAGON_VIEWPORT_SIZE,
                y = size.height / HEXAGON_VIEWPORT_SIZE,
            )
        },
    )
}

/** An [icon] centered on a hexagon of [containerColor]. Its size comes from [modifier]. */
@Composable
internal fun HexagonIcon(
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .background(
                color = containerColor,
                shape = HexagonShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize(GLYPH_SIZE_FRACTION),
            tint = contentColor,
        )
    }
}

@PreviewLightDark
@Composable
private fun HexagonIconPreview() {
    BackupPreviewTheme {
        HexagonIcon(
            icon = SmartphoneIcon,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier
                .padding(24.dp)
                .size(PreviewHexagonIconSize),
        )
    }
}
