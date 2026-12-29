package app.grapheneos.backup.ui.choose.screen

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.ui.choose.screen.model.CategorySummary
import app.grapheneos.backup.ui.choose.screen.model.CategoryUiModel
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-port")
internal class ChooseScreenFoldersCountLineTest {
    @Test
    fun countLine_someFoldersSelected_showsFoldersAndSize() {
        runComposeUiTest {
            val row = CategoryUiModel(
                category = DataCategory.PHOTOS,
                checked = true,
                summary = CategorySummary.SomeFolders(
                    folderCount = 7,
                    selectedFolderCount = 5,
                    sizeBytes = 22_200_000_000,
                ),
            )
            val screenModel = createChooseScreenModel(
                initialUiState = everyCategoryCounted.copy(categories = persistentListOf(row)),
            )

            setChooseScreen(screenModel = screenModel)

            onNodeWithText("5 of 7 folders · 22.2 GB").assertIsDisplayed()
        }
    }
}
