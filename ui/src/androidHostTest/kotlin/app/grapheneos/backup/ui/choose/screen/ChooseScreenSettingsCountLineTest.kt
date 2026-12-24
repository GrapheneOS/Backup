package app.grapheneos.backup.ui.choose.screen

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.ui.choose.screen.model.CategorySummary
import app.grapheneos.backup.ui.choose.screen.model.CategoryUiModel
import app.grapheneos.backup.ui.choose.screen.model.ChooseUiState
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-port")
internal class ChooseScreenSettingsCountLineTest {
    @Test
    fun countLine_everyGroupSelected_showsSupportedGroups() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(
                initialUiState = settingsWith(groupCount = 2, selectedGroupCount = 2),
            )

            setChooseScreen(screenModel = screenModel)

            onNodeWithText("Supported: 2 groups").assertIsDisplayed()
        }
    }

    @Test
    fun countLine_oneGroupSelected_showsSelectedOfAllGroups() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(
                initialUiState = settingsWith(groupCount = 2, selectedGroupCount = 1),
            )

            setChooseScreen(screenModel = screenModel)

            onNodeWithText("1 of 2 groups").assertIsDisplayed()
        }
    }

    private fun settingsWith(groupCount: Int, selectedGroupCount: Int): ChooseUiState {
        val settings = CategoryUiModel(
            category = DataCategory.SETTINGS,
            checked = true,
            summary = CategorySummary.Settings(
                groupCount = groupCount,
                selectedGroupCount = selectedGroupCount,
                sizeBytes = 1_000_000,
            ),
        )

        return everyCategoryCounted.copy(categories = persistentListOf(settings))
    }
}
