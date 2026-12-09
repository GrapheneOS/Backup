package app.grapheneos.backup.ui.choose.screen

import app.cash.turbine.test
import app.grapheneos.backup.source.d2d.data.model.PhoneDisconnectedException
import app.grapheneos.backup.ui.choose.data.contactsInventory
import app.grapheneos.backup.ui.choose.data.freeSpaceReadings
import app.grapheneos.backup.ui.choose.data.fullInventory
import app.grapheneos.backup.ui.choose.data.inventoryUpdates
import app.grapheneos.backup.ui.choose.screen.model.ChooseEffect
import app.grapheneos.backup.ui.choose.screen.model.ChooseUiState
import app.grapheneos.backup.ui.testutil.runViewModelTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.runCurrent

internal class ChooseViewModelDisconnectTest {
    @Test
    fun inventory_phoneDisconnected_sendsPhoneDisconnected(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createChooseViewModel(dispatcher = dispatcher, inventory = inventory)

            inventory.close(cause = PhoneDisconnectedException())

            viewModel.effects.test {
                assertEquals(expected = ChooseEffect.PhoneDisconnected, actual = awaitItem())
            }
        }
    }

    @Test
    fun inventory_phoneDisconnectedWhileCounting_sendsPhoneDisconnected(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createChooseViewModel(dispatcher = dispatcher, inventory = inventory)

            inventory.send(listOf(contactsInventory))
            runCurrent()
            inventory.close(cause = PhoneDisconnectedException())

            viewModel.effects.test {
                assertEquals(expected = ChooseEffect.PhoneDisconnected, actual = awaitItem())
            }
        }
    }

    @Test
    fun inventory_phoneDisconnectedWhileCounting_showsDisconnected(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createChooseViewModel(dispatcher = dispatcher, inventory = inventory)

            inventory.send(listOf(contactsInventory))
            inventory.close(cause = PhoneDisconnectedException())
            runCurrent()

            assertIs<ChooseUiState.Disconnected>(value = viewModel.uiState.value)
        }
    }

    @Test
    fun inventory_phoneDisconnected_showsDisconnected(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createChooseViewModel(dispatcher = dispatcher, inventory = inventory)

            inventory.send(fullInventory)
            inventory.close(cause = PhoneDisconnectedException())
            runCurrent()

            assertIs<ChooseUiState.Disconnected>(value = viewModel.uiState.value)
        }
    }

    @Test
    fun freeSpace_afterDisconnect_staysDisconnected(): TestResult {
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
            inventory.close(cause = PhoneDisconnectedException())
            runCurrent()
            freeSpace.send(64_000)
            runCurrent()

            assertIs<ChooseUiState.Disconnected>(value = viewModel.uiState.value)
        }
    }

    @Test
    fun startTransferClick_afterDisconnect_sendsNoStartTransfer(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createChooseViewModel(dispatcher = dispatcher, inventory = inventory)

            inventory.send(fullInventory)
            inventory.close(cause = PhoneDisconnectedException())
            runCurrent()
            viewModel.onStartTransferClick()
            runCurrent()

            viewModel.effects.test {
                assertEquals(expected = ChooseEffect.PhoneDisconnected, actual = awaitItem())
                expectNoEvents()
            }
        }
    }
}
