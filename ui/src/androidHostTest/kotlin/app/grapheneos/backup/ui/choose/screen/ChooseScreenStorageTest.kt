package app.grapheneos.backup.ui.choose.screen

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import app.grapheneos.backup.ui.choose.screen.model.StorageSelection
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.choose_counting
import app.grapheneos.backup.ui.resources.storage_nothing
import kotlin.test.Test
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-port")
internal class ChooseScreenStorageTest {
    @Test
    fun storageCard_counted_showsSelectedSize() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(initialUiState = everyCategoryCounted)

            setChooseScreen(screenModel = screenModel)

            onNodeWithText("27.9 GB selected").performScrollTo().assertIsDisplayed()
        }
    }

    @Test
    fun storageCard_counting_showsCounting() {
        runComposeUiTest {
            val storage = everyCategoryCounted.storage.copy(selection = StorageSelection.Counting)
            val screenModel = createChooseScreenModel(
                initialUiState = everyCategoryCounted.copy(storage = storage),
            )

            setChooseScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.choose_counting))
                .performScrollTo()
                .assertIsDisplayed()
        }
    }

    @Test
    fun storageCard_everyCategoryOff_showsNothingSelected() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(initialUiState = everyCategoryOff)

            setChooseScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.storage_nothing))
                .performScrollTo()
                .assertIsDisplayed()
        }
    }

    @Test
    fun storageCard_freeSpaceKnown_showsFreeSpace() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(initialUiState = everyCategoryCounted)

            setChooseScreen(screenModel = screenModel)

            onNodeWithText("98 GB free on this device").performScrollTo().assertIsDisplayed()
        }
    }

    @Test
    fun storageCard_counted_readsAsOneNode() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(initialUiState = everyCategoryCounted)

            setChooseScreen(screenModel = screenModel)

            onNode(hasText("27.9 GB selected") and hasText("98 GB free on this device"))
                .assertExists()
        }
    }

    @Test
    fun storageCard_freeSpaceUnknown_leavesFreeSpaceOut() {
        runComposeUiTest {
            val storage = everyCategoryCounted.storage.copy(freeBytes = null)
            val screenModel = createChooseScreenModel(
                initialUiState = everyCategoryCounted.copy(storage = storage),
            )

            setChooseScreen(screenModel = screenModel)

            onNodeWithText(
                text = "free on this device",
                substring = true,
            ).assertDoesNotExist()
        }
    }
}
