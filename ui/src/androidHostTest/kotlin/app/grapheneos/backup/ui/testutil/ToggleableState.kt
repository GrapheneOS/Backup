package app.grapheneos.backup.ui.testutil

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.SemanticsMatcher

internal fun hasToggleableState(state: ToggleableState): SemanticsMatcher {
    return SemanticsMatcher.expectValue(
        key = SemanticsProperties.ToggleableState,
        expectedValue = state,
    )
}
