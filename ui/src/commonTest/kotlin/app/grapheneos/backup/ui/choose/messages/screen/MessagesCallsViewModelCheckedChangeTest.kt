package app.grapheneos.backup.ui.choose.messages.screen

import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.ui.choose.data.SelectionRepository
import app.grapheneos.backup.ui.choose.data.SelectionRepositoryImpl
import app.grapheneos.backup.ui.choose.data.fullInventory
import app.grapheneos.backup.ui.choose.data.inventoryUpdates
import app.grapheneos.backup.ui.choose.data.model.MessagesPart
import app.grapheneos.backup.ui.choose.data.sampleConnectionId
import app.grapheneos.backup.ui.choose.messages.screen.model.MessagesCallsUiState
import app.grapheneos.backup.ui.testutil.runViewModelTest
import dev.mokkery.spy
import dev.mokkery.verify
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.runCurrent

internal class MessagesCallsViewModelCheckedChangeTest {
    @Test
    fun partCheckedChange_smsOff_keepsAttachmentsChecked(): TestResult {
        return runViewModelTest { dispatcher ->
            val viewModel = createMessagesCallsViewModel(dispatcher = dispatcher)

            viewModel.onPartCheckedChange(part = MessagesPart.SMS, checked = false)
            runCurrent()

            assertEquals(
                expected = MessagesCallsUiState(
                    smsChecked = false,
                    attachmentsChecked = true,
                    callsChecked = true,
                    counts = null,
                ),
                actual = viewModel.uiState.value,
            )
        }
    }

    @Test
    fun partCheckedChange_callsOffAfterSmsOff_keepsBothSwitchesOff(): TestResult {
        return runViewModelTest { dispatcher ->
            val viewModel = createMessagesCallsViewModel(dispatcher = dispatcher)

            viewModel.onPartCheckedChange(part = MessagesPart.SMS, checked = false)
            viewModel.onPartCheckedChange(part = MessagesPart.CALLS, checked = false)
            runCurrent()

            assertEquals(
                expected = MessagesCallsUiState(
                    smsChecked = false,
                    attachmentsChecked = true,
                    callsChecked = false,
                    counts = null,
                ),
                actual = viewModel.uiState.value,
            )
        }
    }

    @Test
    fun partCheckedChange_smsOnAfterAttachmentsOff_keepsAttachmentsOff(): TestResult {
        return runViewModelTest { dispatcher ->
            val viewModel = createMessagesCallsViewModel(dispatcher = dispatcher)

            viewModel.onPartCheckedChange(part = MessagesPart.ATTACHMENTS, checked = false)
            viewModel.onPartCheckedChange(part = MessagesPart.SMS, checked = false)
            viewModel.onPartCheckedChange(part = MessagesPart.SMS, checked = true)
            runCurrent()

            assertFalse(actual = viewModel.uiState.value.attachmentsChecked)
        }
    }

    @Test
    fun partCheckedChange_smsOnAgain_checksAttachmentsAgain(): TestResult {
        return runViewModelTest { dispatcher ->
            val viewModel = createMessagesCallsViewModel(dispatcher = dispatcher)

            viewModel.onPartCheckedChange(part = MessagesPart.SMS, checked = false)
            viewModel.onPartCheckedChange(part = MessagesPart.SMS, checked = true)
            runCurrent()

            assertTrue(actual = viewModel.uiState.value.attachmentsChecked)
        }
    }

    @Test
    fun partCheckedChange_smsOff_switchesSmsOff(): TestResult {
        return runViewModelTest { dispatcher ->
            val selectionRepository = spy<SelectionRepository>(SelectionRepositoryImpl())
            val viewModel = createMessagesCallsViewModel(
                dispatcher = dispatcher,
                selectionRepository = selectionRepository,
            )

            viewModel.onPartCheckedChange(part = MessagesPart.SMS, checked = false)

            verify {
                selectionRepository.setMessagesPartChecked(
                    connectionId = sampleConnectionId,
                    part = MessagesPart.SMS,
                    checked = false,
                )
            }
        }
    }

    @Test
    fun partCheckedChange_attachmentsOff_unchecksOnlyAttachments(): TestResult {
        return runViewModelTest { dispatcher ->
            val viewModel = createMessagesCallsViewModel(dispatcher = dispatcher)

            viewModel.onPartCheckedChange(part = MessagesPart.ATTACHMENTS, checked = false)
            runCurrent()

            assertEquals(
                expected = everyPartChecked.copy(attachmentsChecked = false),
                actual = viewModel.uiState.value,
            )
        }
    }

    @Test
    fun partCheckedChange_callsOnWhileCategoryOff_checksOnlyCalls(): TestResult {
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

            viewModel.onPartCheckedChange(part = MessagesPart.CALLS, checked = true)
            runCurrent()

            assertEquals(
                expected = everyPartChecked.copy(smsChecked = false),
                actual = viewModel.uiState.value,
            )
        }
    }

    @Test
    fun partCheckedChange_smsOffAfterCounted_keepsCounts(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createMessagesCallsViewModel(
                dispatcher = dispatcher,
                inventory = inventory,
            )
            inventory.send(fullInventory)
            runCurrent()

            viewModel.onPartCheckedChange(part = MessagesPart.SMS, checked = false)
            runCurrent()

            assertEquals(expected = fullCounts, actual = viewModel.uiState.value.counts)
        }
    }
}
