package app.grapheneos.backup.ui.common.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.ComposeUiTestConfig
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.core.DeviceTheme
import app.grapheneos.backup.ui.testutil.RingSide
import app.grapheneos.backup.ui.testutil.pixelAt
import app.grapheneos.backup.ui.testutil.ringPoint
import kotlin.test.Test
import kotlin.test.assertNotEquals
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val FIRST_ITEM = "Camera"
private const val SECOND_ITEM = "Movies"
private const val THIRD_ITEM = "Telegram"

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w412dp-h915dp-port")
internal class CheckboxListItemTest {
    @Test
    fun item_keyboardFocus_drawsFocusRingOverNextItem() {
        runComposeUiTest(
            config = ComposeUiTestConfig(inputMode = InputMode.Keyboard),
        ) {
            setContent {
                DeviceTheme {
                    Column(
                        modifier = Modifier
                            .padding(8.dp),
                    ) {
                        listOf(FIRST_ITEM, SECOND_ITEM, THIRD_ITEM).forEach { name ->
                            CheckboxListItem(
                                checkboxState = ToggleableState.On,
                                onClick = {},
                            ) {
                                Text(
                                    text = name,
                                )
                            }
                        }
                    }
                }
            }

            val firstItem = onNodeWithText(FIRST_ITEM)
            // Inside the second item. Its own background changes with the focus, so the third item is
            // focused for the comparison.
            val point = ringPoint(node = firstItem, side = RingSide.Bottom)

            onNodeWithText(THIRD_ITEM).requestFocus()
            val unfocusedPixel = pixelAt(point = point)

            firstItem.requestFocus()

            assertNotEquals(illegal = unfocusedPixel, actual = pixelAt(point = point))
        }
    }
}
