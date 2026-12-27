package app.grapheneos.backup.ui.choose.category.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.navigation.WindowLayout
import app.grapheneos.backup.ui.navigation.WindowWidthClass

// A focused first row draws its ring 5dp above itself, and the scrolling column clips anything
// above its top edge.
private val ListTopPadding = 8.dp

@Immutable
internal data class CategoryArrangement(
    val contentPadding: PaddingValues,
    val itemSpacing: Dp,
    val subtitleInTopBar: Boolean,
)

// Wide windows open the category full screen until they get the list-detail layout.
internal fun categoryArrangementOf(layout: WindowLayout): CategoryArrangement {
    return when (layout.short) {
        true -> shortArrangement(widthClass = layout.widthClass)
        false -> tallArrangement()
    }
}

private fun tallArrangement(): CategoryArrangement {
    return CategoryArrangement(
        contentPadding = PaddingValues(
            start = 24.dp,
            top = ListTopPadding,
            end = 24.dp,
            bottom = 24.dp,
        ),
        itemSpacing = 16.dp,
        subtitleInTopBar = true,
    )
}

private fun shortArrangement(widthClass: WindowWidthClass): CategoryArrangement {
    return CategoryArrangement(
        contentPadding = PaddingValues(
            start = 24.dp,
            top = ListTopPadding,
            end = 24.dp,
            bottom = 12.dp,
        ),
        itemSpacing = 12.dp,
        // With large text the title and the subtitle wrap in a narrow window, and a top bar with both
        // would leave no room for the list.
        subtitleInTopBar = when (widthClass) {
            WindowWidthClass.Compact -> false

            WindowWidthClass.Medium,
            WindowWidthClass.Expanded,
            -> true
        },
    )
}
