package app.grapheneos.backup.ui.connect.screen

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import app.grapheneos.backup.source.d2d.data.model.PhoneId
import app.grapheneos.backup.source.d2d.data.model.SourcePhone
import app.grapheneos.backup.ui.connect.screen.model.ConnectUiState
import kotlin.test.Test
import kotlinx.collections.immutable.toPersistentList
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "ru-rRU-w1280dp-h800dp-land")
internal class ConnectScreenPluralTest {
    @Test
    fun body_russianSystemTwentyOnePhones_countsPhonesInEnglishPlural() {
        runComposeUiTest {
            val phones = (1..21).map { number ->
                SourcePhone(id = PhoneId(value = "$number"), name = "Phone $number")
            }
            val screenModel = createConnectScreenModel(
                initialUiState = ConnectUiState.Choose(
                    phones = phones.toPersistentList(),
                    selected = phones.first(),
                ),
            )

            setConnectScreen(screenModel = screenModel)

            onNodeWithText("21 devices found. Pick the one to copy from.").assertIsDisplayed()
        }
    }
}
