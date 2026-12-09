package app.grapheneos.backup.ui.choose.screen

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import app.grapheneos.backup.ui.choose.screen.model.ChooseUiState
import app.grapheneos.backup.ui.choose.screen.model.StorageSelection
import app.grapheneos.backup.ui.choose.screen.model.StorageUiModel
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
    fun storageCard_counting_showsCounting() {
        runComposeUiTest {
            val storage = StorageUiModel(
                selection = StorageSelection.Counting,
                freeBytes = 98_000_000_000,
            )
            val screenModel = createChooseScreenModel(
                initialUiState = stateShowing(storage = storage),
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
    fun storageCard_counted_readsSizeAndFreeSpaceTogether() {
        runComposeUiTest {
            val storage = StorageUiModel(
                selection = StorageSelection.Selected(
                    bytes = 27_900_000_000,
                    freeSpaceFraction = 0.3f,
                ),
                freeBytes = 98_000_000_000,
            )
            val screenModel = createChooseScreenModel(
                initialUiState = stateShowing(storage = storage),
            )

            setChooseScreen(screenModel = screenModel)

            onNode(hasText("27.9 GB selected") and hasText("98 GB free on this device"))
                .performScrollTo()
                .assertIsDisplayed()
        }
    }

    @Test
    fun storageCard_freeSpaceUnknown_leavesFreeSpaceOut() {
        runComposeUiTest {
            val storage = StorageUiModel(
                selection = StorageSelection.Selected(
                    bytes = 27_900_000_000,
                    freeSpaceFraction = 0.3f,
                ),
                freeBytes = null,
            )
            val screenModel = createChooseScreenModel(
                initialUiState = stateShowing(storage = storage),
            )

            setChooseScreen(screenModel = screenModel)

            onNodeWithText(
                text = "free on this device",
                substring = true,
            ).assertDoesNotExist()
        }
    }

    private fun stateShowing(storage: StorageUiModel): ChooseUiState {
        return everyCategoryCounted.copy(storage = storage)
    }
}
