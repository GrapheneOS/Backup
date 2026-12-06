package org.grapheneos.backup.ui.common.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * A Google Material Symbols Rounded symbol (weight 400, optical size 24) at 24dp, drawn by [draw]
 * on the 960-unit grid and built on first use. Each symbol is a top-level property in its own file.
 */
internal fun materialSymbol(
    name: String,
    autoMirror: Boolean = false,
    draw: PathBuilder.() -> Unit,
): Lazy<ImageVector> {
    return lazy {
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 960f,
            viewportHeight = 960f,
            autoMirror = autoMirror,
        ).apply {
            path(
                fill = SolidColor(Color.Black),
                pathBuilder = draw,
            )
        }.build()
    }
}

/** The phone body that the `smartphone` and `install_mobile` symbols share. */
internal val PhoneOutline: PathBuilder.() -> Unit = {
    moveTo(280f, 920f)
    quadTo(247f, 920f, 223.5f, 896.5f)
    reflectiveQuadTo(200f, 840f)
    verticalLineTo(120f)
    quadTo(200f, 87f, 223.5f, 63.5f)
    reflectiveQuadTo(280f, 40f)
    horizontalLineTo(680f)
    quadTo(713f, 40f, 736.5f, 63.5f)
    reflectiveQuadTo(760f, 120f)
    verticalLineTo(244f)
    quadTo(778f, 251f, 789f, 266f)
    reflectiveQuadTo(800f, 300f)
    verticalLineTo(380f)
    quadTo(800f, 399f, 789f, 414f)
    reflectiveQuadTo(760f, 436f)
    verticalLineTo(840f)
    quadTo(760f, 873f, 736.5f, 896.5f)
    reflectiveQuadTo(680f, 920f)
    close()

    moveTo(280f, 840f)
    horizontalLineTo(680f)
    verticalLineTo(120f)
    horizontalLineTo(280f)
    close()
}
