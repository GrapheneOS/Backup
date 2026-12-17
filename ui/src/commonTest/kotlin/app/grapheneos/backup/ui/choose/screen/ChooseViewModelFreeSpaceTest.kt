package app.grapheneos.backup.ui.choose.screen

import app.grapheneos.backup.ui.choose.data.FULL_INVENTORY_BYTES
import app.grapheneos.backup.ui.choose.data.contactsInventory
import app.grapheneos.backup.ui.choose.data.freeSpaceReadings
import app.grapheneos.backup.ui.choose.data.fullInventory
import app.grapheneos.backup.ui.choose.data.inventoryUpdates
import app.grapheneos.backup.ui.choose.screen.model.StorageSelection
import app.grapheneos.backup.ui.choose.screen.model.StorageUiModel
import app.grapheneos.backup.ui.testutil.runViewModelTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.runCurrent

internal class ChooseViewModelFreeSpaceTest {
    @Test
    fun freeSpace_reported_showsStorageSelectionFraction(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val freeSpace = freeSpaceReadings()
            val viewModel = createChooseViewModel(
                dispatcher = dispatcher,
                inventory = inventory,
                freeSpace = freeSpace,
            )

            showScreen(viewModel = viewModel, dispatcher = dispatcher)
            inventory.send(fullInventory)
            freeSpace.send(64_000)
            runCurrent()

            assertEquals(
                expected = StorageUiModel(
                    selection = StorageSelection.Selected(
                        bytes = FULL_INVENTORY_BYTES,
                        freeSpaceFraction = 0.25f,
                    ),
                    freeBytes = 64_000,
                ),
                actual = viewModel.uiState.value.storage,
            )
        }
    }

    @Test
    fun freeSpace_unknown_showsNoStorageSelectionFraction(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createChooseViewModel(dispatcher = dispatcher, inventory = inventory)

            showScreen(viewModel = viewModel, dispatcher = dispatcher)
            inventory.send(fullInventory)
            runCurrent()

            assertEquals(
                expected = StorageUiModel(
                    selection = StorageSelection.Selected(
                        bytes = FULL_INVENTORY_BYTES,
                        freeSpaceFraction = null,
                    ),
                    freeBytes = null,
                ),
                actual = viewModel.uiState.value.storage,
            )
        }
    }

    @Test
    fun freeSpace_categoryBeingCounted_showsNoStorageSelectionFraction(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val freeSpace = freeSpaceReadings()
            val viewModel = createChooseViewModel(
                dispatcher = dispatcher,
                inventory = inventory,
                freeSpace = freeSpace,
            )

            showScreen(viewModel = viewModel, dispatcher = dispatcher)
            inventory.send(listOf(contactsInventory))
            freeSpace.send(64_000)
            runCurrent()

            assertEquals(
                expected = StorageUiModel(
                    selection = StorageSelection.Counting,
                    freeBytes = 64_000,
                ),
                actual = viewModel.uiState.value.storage,
            )
        }
    }

    @Test
    fun freeSpace_screenNotShown_readsNothing(): TestResult {
        return runViewModelTest { dispatcher ->
            val freeSpace = freeSpaceReadings()
            val viewModel = createChooseViewModel(dispatcher = dispatcher, freeSpace = freeSpace)

            freeSpace.send(64_000)
            runCurrent()

            assertNull(actual = viewModel.uiState.value.storage.freeBytes)
        }
    }

    @Test
    fun freeSpace_screenHidden_stopsReading(): TestResult {
        return runViewModelTest { dispatcher ->
            val freeSpace = freeSpaceReadings()
            val viewModel = createChooseViewModel(dispatcher = dispatcher, freeSpace = freeSpace)
            val screen = showScreen(viewModel = viewModel, dispatcher = dispatcher)

            freeSpace.send(64_000)
            runCurrent()
            screen.cancel()
            runCurrent()
            freeSpace.send(8_000)
            runCurrent()

            assertEquals(expected = 64_000L, actual = viewModel.uiState.value.storage.freeBytes)
        }
    }

    @Test
    fun freeSpace_screenShownAgain_resumesReading(): TestResult {
        return runViewModelTest { dispatcher ->
            val freeSpace = freeSpaceReadings()
            val viewModel = createChooseViewModel(dispatcher = dispatcher, freeSpace = freeSpace)
            val screen = showScreen(viewModel = viewModel, dispatcher = dispatcher)

            freeSpace.send(64_000)
            runCurrent()
            screen.cancel()
            runCurrent()
            showScreen(viewModel = viewModel, dispatcher = dispatcher)
            freeSpace.send(8_000)
            runCurrent()

            assertEquals(expected = 8_000L, actual = viewModel.uiState.value.storage.freeBytes)
        }
    }
}
