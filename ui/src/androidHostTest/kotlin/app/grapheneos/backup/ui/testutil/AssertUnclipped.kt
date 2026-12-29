package app.grapheneos.backup.ui.testutil

import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import kotlin.test.assertEquals

internal fun assertUnclipped(node: SemanticsNodeInteraction) {
    assertEquals(
        expected = node.getUnclippedBoundsInRoot(),
        actual = node.getBoundsInRoot(),
    )
}
