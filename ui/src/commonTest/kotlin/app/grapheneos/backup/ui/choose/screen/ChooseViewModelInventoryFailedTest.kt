package app.grapheneos.backup.ui.choose.screen

import app.cash.turbine.test
import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.source.d2d.data.model.InventoryReadException
import app.grapheneos.backup.source.d2d.data.model.PhoneDisconnectedException
import app.grapheneos.backup.ui.choose.data.FULL_INVENTORY_BYTES
import app.grapheneos.backup.ui.choose.data.SelectionRepository
import app.grapheneos.backup.ui.choose.data.SelectionRepositoryImpl
import app.grapheneos.backup.ui.choose.data.contactsInventory
import app.grapheneos.backup.ui.choose.data.filesInventory
import app.grapheneos.backup.ui.choose.data.freeSpaceReadings
import app.grapheneos.backup.ui.choose.data.fullInventory
import app.grapheneos.backup.ui.choose.data.inventoryUpdates
import app.grapheneos.backup.ui.choose.data.onlyCameraInventory
import app.grapheneos.backup.ui.choose.data.photosInventory
import app.grapheneos.backup.ui.choose.data.selectOnlyScreenshots
import app.grapheneos.backup.ui.choose.screen.model.ChooseEffect
import app.grapheneos.backup.ui.choose.screen.model.ChooseUiState
import app.grapheneos.backup.ui.choose.screen.model.StorageSelection
import app.grapheneos.backup.ui.testutil.runViewModelTest
import dev.mokkery.spy
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.runCurrent

internal class ChooseViewModelInventoryFailedTest {
    @Test
    fun inventory_readFailsWhileCounting_showsInventoryFailed(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createChooseViewModel(dispatcher = dispatcher, inventory = inventory)

            inventory.send(listOf(contactsInventory))
            inventory.close(cause = InventoryReadException())
            runCurrent()

            assertIs<ChooseUiState.InventoryFailed>(value = viewModel.uiState.value)
        }
    }

    @Test
    fun inventory_readFails_sendsNoEffect(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createChooseViewModel(dispatcher = dispatcher, inventory = inventory)

            inventory.close(cause = InventoryReadException())
            runCurrent()

            viewModel.effects.test {
                expectNoEvents()
            }
        }
    }

    @Test
    fun startTransferClick_inventoryFailed_sendsNoEffect(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createChooseViewModel(dispatcher = dispatcher, inventory = inventory)

            inventory.close(cause = InventoryReadException())
            runCurrent()
            viewModel.onStartTransferClick()

            viewModel.effects.test {
                expectNoEvents()
            }
        }
    }

    @Test
    fun tryAgainClick_inventoryFailed_showsCounting(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createChooseViewModel(dispatcher = dispatcher, inventory = inventory)

            inventory.send(fullInventory)
            inventory.close(cause = InventoryReadException())
            runCurrent()
            viewModel.onTryAgainClick()
            runCurrent()

            assertEquals(
                expected = StorageSelection.Counting,
                actual = viewModel.choosing().storage.selection,
            )
        }
    }

    @Test
    fun tryAgainClick_categorySwitchedOff_keepsItOff(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val inventoryAfterRetry = inventoryUpdates()
            val viewModel = createChooseViewModel(
                dispatcher = dispatcher,
                inventory = inventory,
                inventoryAfterRetry = inventoryAfterRetry,
            )

            viewModel.onCategoryCheckedChange(category = DataCategory.PHOTOS, checked = false)
            inventory.close(cause = InventoryReadException())
            runCurrent()
            viewModel.onTryAgainClick()
            inventoryAfterRetry.send(fullInventory)
            runCurrent()

            assertEquals(
                expected = StorageSelection.Selected(
                    bytes = FULL_INVENTORY_BYTES - photosInventory.sizeBytes,
                    freeSpaceFraction = null,
                ),
                actual = viewModel.choosing().storage.selection,
            )
        }
    }

    @Test
    fun tryAgainClick_onlySelectedFolderGone_switchesPhotosOff(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val inventoryAfterRetry = inventoryUpdates()
            val selectionRepository = spy<SelectionRepository>(SelectionRepositoryImpl())
            selectionRepository.selectOnlyScreenshots()
            val viewModel = createChooseViewModel(
                dispatcher = dispatcher,
                inventory = inventory,
                inventoryAfterRetry = inventoryAfterRetry,
                selectionRepository = selectionRepository,
            )

            inventory.close(cause = InventoryReadException())
            runCurrent()
            viewModel.onTryAgainClick()
            inventoryAfterRetry.send(
                listOf(contactsInventory, onlyCameraInventory, filesInventory),
            )
            runCurrent()

            val photos = viewModel.choosing().categories.first { row ->
                row.category == DataCategory.PHOTOS
            }
            assertFalse(actual = photos.checked)
        }
    }

    @Test
    fun tryAgainClick_freeSpaceKnown_keepsFreeSpace(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val freeSpace = freeSpaceReadings()
            val viewModel = createChooseViewModel(
                dispatcher = dispatcher,
                inventory = inventory,
                freeSpace = freeSpace,
            )

            showScreen(viewModel = viewModel, dispatcher = dispatcher)
            freeSpace.send(64_000)
            runCurrent()
            inventory.close(cause = InventoryReadException())
            runCurrent()
            viewModel.onTryAgainClick()
            runCurrent()

            assertEquals(expected = 64_000L, actual = viewModel.choosing().storage.freeBytes)
        }
    }

    @Test
    fun tryAgainClick_phoneDisconnectedMeanwhile_sendsPhoneDisconnected(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val inventoryAfterRetry = inventoryUpdates()
            val viewModel = createChooseViewModel(
                dispatcher = dispatcher,
                inventory = inventory,
                inventoryAfterRetry = inventoryAfterRetry,
            )

            inventory.close(cause = InventoryReadException())
            runCurrent()
            inventoryAfterRetry.close(cause = PhoneDisconnectedException())
            viewModel.onTryAgainClick()

            viewModel.effects.test {
                assertEquals(expected = ChooseEffect.PhoneDisconnected, actual = awaitItem())
            }
        }
    }

    @Test
    fun tryAgainClick_phoneDisconnectedMeanwhile_showsDisconnected(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val inventoryAfterRetry = inventoryUpdates()
            val viewModel = createChooseViewModel(
                dispatcher = dispatcher,
                inventory = inventory,
                inventoryAfterRetry = inventoryAfterRetry,
            )

            inventory.close(cause = InventoryReadException())
            runCurrent()
            inventoryAfterRetry.close(cause = PhoneDisconnectedException())
            viewModel.onTryAgainClick()
            runCurrent()

            assertFalse(actual = viewModel.choosing().connected)
        }
    }

    @Test
    fun tryAgainClick_readFailsAgain_showsInventoryFailed(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val inventoryAfterRetry = inventoryUpdates()
            val viewModel = createChooseViewModel(
                dispatcher = dispatcher,
                inventory = inventory,
                inventoryAfterRetry = inventoryAfterRetry,
            )

            inventory.close(cause = InventoryReadException())
            runCurrent()
            inventoryAfterRetry.close(cause = InventoryReadException())
            viewModel.onTryAgainClick()
            runCurrent()

            assertIs<ChooseUiState.InventoryFailed>(value = viewModel.uiState.value)
        }
    }
}
