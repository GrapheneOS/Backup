package app.grapheneos.backup.ui.choose.messages.screen

import app.cash.turbine.test
import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.source.d2d.data.model.InventoryReadException
import app.grapheneos.backup.source.d2d.data.model.PhoneDisconnectedException
import app.grapheneos.backup.ui.choose.data.SelectionRepository
import app.grapheneos.backup.ui.choose.data.SelectionRepositoryImpl
import app.grapheneos.backup.ui.choose.data.contactsInventory
import app.grapheneos.backup.ui.choose.data.fullInventory
import app.grapheneos.backup.ui.choose.data.inventoryUpdates
import app.grapheneos.backup.ui.choose.data.model.MessagesPart
import app.grapheneos.backup.ui.choose.data.sampleConnectionId
import app.grapheneos.backup.ui.choose.data.uncheckEveryMessagesPart
import app.grapheneos.backup.ui.choose.messages.screen.model.MessagesCallsEffect
import app.grapheneos.backup.ui.choose.messages.screen.model.MessagesCallsUiState
import app.grapheneos.backup.ui.testutil.runViewModelTest
import dev.mokkery.spy
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.runCurrent

internal class MessagesCallsViewModelTest {
    @Test
    fun init_callsOff_startsWithCallsUnchecked(): TestResult {
        return runViewModelTest { dispatcher ->
            val selectionRepository = spy<SelectionRepository>(SelectionRepositoryImpl())
            selectionRepository.setMessagesPartChecked(
                connectionId = sampleConnectionId,
                part = MessagesPart.CALLS,
                checked = false,
            )

            val viewModel = createMessagesCallsViewModel(
                dispatcher = dispatcher,
                selectionRepository = selectionRepository,
            )

            // The screen draws its first frame before the dispatcher runs, so no runCurrent() here.
            assertEquals(
                expected = everyPartChecked.copy(callsChecked = false),
                actual = viewModel.uiState.value,
            )
        }
    }

    @Test
    fun init_everyPartOff_showsEveryPartOff(): TestResult {
        return runViewModelTest { dispatcher ->
            val selectionRepository = spy<SelectionRepository>(SelectionRepositoryImpl())
            selectionRepository.uncheckEveryMessagesPart()

            val viewModel = createMessagesCallsViewModel(
                dispatcher = dispatcher,
                selectionRepository = selectionRepository,
            )
            runCurrent()

            assertEquals(
                expected = MessagesCallsUiState(
                    smsChecked = false,
                    attachmentsChecked = false,
                    callsChecked = false,
                    counts = null,
                ),
                actual = viewModel.uiState.value,
            )
        }
    }

    @Test
    fun init_categoryOff_showsSmsAndCallsOff(): TestResult {
        return runViewModelTest { dispatcher ->
            val selectionRepository = spy<SelectionRepository>(SelectionRepositoryImpl())
            selectionRepository.setCategoryChecked(
                connectionId = sampleConnectionId,
                category = DataCategory.MESSAGES_CALLS,
                checked = false,
            )

            val viewModel = createMessagesCallsViewModel(
                dispatcher = dispatcher,
                selectionRepository = selectionRepository,
            )
            runCurrent()

            assertEquals(
                expected = everyPartChecked.copy(smsChecked = false, callsChecked = false),
                actual = viewModel.uiState.value,
            )
        }
    }

    @Test
    fun inventory_messagesCounted_fillsCounts(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createMessagesCallsViewModel(
                dispatcher = dispatcher,
                inventory = inventory,
            )

            inventory.send(fullInventory)
            runCurrent()

            assertEquals(expected = fullCounts, actual = viewModel.uiState.value.counts)
        }
    }

    @Test
    fun inventory_messagesNotCountedYet_keepsCounting(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createMessagesCallsViewModel(
                dispatcher = dispatcher,
                inventory = inventory,
            )

            inventory.send(listOf(contactsInventory))
            runCurrent()

            assertNull(actual = viewModel.uiState.value.counts)
        }
    }

    @Test
    fun inventory_countedAfterCallsOff_keepsCallsOff(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createMessagesCallsViewModel(
                dispatcher = dispatcher,
                inventory = inventory,
            )
            viewModel.onPartCheckedChange(part = MessagesPart.CALLS, checked = false)
            runCurrent()

            inventory.send(fullInventory)
            runCurrent()

            assertFalse(actual = viewModel.uiState.value.callsChecked)
        }
    }

    @Test
    fun inventory_phoneDisconnected_sendsPhoneDisconnected(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createMessagesCallsViewModel(
                dispatcher = dispatcher,
                inventory = inventory,
            )

            inventory.close(cause = PhoneDisconnectedException())

            viewModel.effects.test {
                assertEquals(
                    expected = MessagesCallsEffect.PhoneDisconnected,
                    actual = awaitItem(),
                )
            }
        }
    }

    @Test
    fun inventory_readFailed_sendsInventoryFailed(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createMessagesCallsViewModel(
                dispatcher = dispatcher,
                inventory = inventory,
            )

            inventory.close(cause = InventoryReadException())

            viewModel.effects.test {
                assertEquals(
                    expected = MessagesCallsEffect.InventoryFailed,
                    actual = awaitItem(),
                )
            }
        }
    }
}
