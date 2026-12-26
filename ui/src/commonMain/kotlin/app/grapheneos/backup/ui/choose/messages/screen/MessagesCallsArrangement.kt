package app.grapheneos.backup.ui.choose.messages.screen

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.navigation.WindowLayout

// A focused first row draws its ring 5dp above itself, and the scrolling column clips anything
// above its top edge.
private val ListTopPadding = 8.dp

@Immutable
internal data class MessagesCallsArrangement(
    val contentPadding: PaddingValues,
    val itemSpacing: Dp,
)

// The width changes nothing yet: wide windows open the category full screen until they get the
// list-detail layout.
internal fun messagesCallsArrangementOf(layout: WindowLayout): MessagesCallsArrangement {
    return when (layout.short) {
        true -> shortArrangement()
        false -> tallArrangement()
    }
}

private fun tallArrangement(): MessagesCallsArrangement {
    return MessagesCallsArrangement(
        contentPadding = PaddingValues(
            start = 24.dp,
            top = ListTopPadding,
            end = 24.dp,
            bottom = 24.dp,
        ),
        itemSpacing = 16.dp,
    )
}

private fun shortArrangement(): MessagesCallsArrangement {
    return MessagesCallsArrangement(
        contentPadding = PaddingValues(
            start = 24.dp,
            top = ListTopPadding,
            end = 24.dp,
            bottom = 12.dp,
        ),
        itemSpacing = 12.dp,
    )
}
