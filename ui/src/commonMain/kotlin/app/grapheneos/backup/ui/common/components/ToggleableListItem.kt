package app.grapheneos.backup.ui.common.components

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState

/**
 * Turns a clickable list item into one checkbox or switch for the keyboard and screen readers. Give
 * the checkbox or switch drawn inside the item no click callback, or it takes the focus separately.
 */
@Composable
internal fun Modifier.toggleableListItem(
    role: Role,
    state: ToggleableState,
    shape: CornerBasedShape,
): Modifier {
    return this
        .keyboardFocusRing(
            shape = shape,
        )
        .semantics {
            this.role = role
            toggleableState = state
        }
}
