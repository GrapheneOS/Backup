package app.grapheneos.backup.ui.choose.category.component

import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.core.DeviceTheme
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.cat_photos
import app.grapheneos.backup.ui.resources.cd_back
import kotlin.test.Test
import kotlin.test.assertEquals
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private val CenterTolerance = 0.5.dp

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-port-xhdpi")
internal class CategoryFrameTest {
    @Test
    fun title_noSubtitle_isLevelWithBackButton() {
        runComposeUiTest {
            setContent {
                DeviceTheme {
                    CategoryFrame(
                        title = Res.string.cat_photos,
                        onBackClick = {},
                        content = {},
                    )
                }
            }

            val title = onNodeWithText(getString(Res.string.cat_photos))
            val backButton = onNodeWithContentDescription(getString(Res.string.cd_back))

            assertEquals(
                expected = verticalCenter(node = backButton).value,
                actual = verticalCenter(node = title).value,
                absoluteTolerance = CenterTolerance.value,
            )
        }
    }
}

private fun verticalCenter(node: SemanticsNodeInteraction): Dp {
    val bounds = node.getUnclippedBoundsInRoot()

    return (bounds.top + bounds.bottom) / 2
}
