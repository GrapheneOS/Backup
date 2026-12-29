package app.grapheneos.backup.ui.choose.screen

import app.grapheneos.backup.source.d2d.data.InventorySource
import app.grapheneos.backup.source.d2d.data.model.CategoryInventory
import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.ui.choose.data.FreeSpaceSource
import app.grapheneos.backup.ui.choose.data.SelectionRepository
import app.grapheneos.backup.ui.choose.data.SelectionRepositoryImpl
import app.grapheneos.backup.ui.choose.data.freeSpaceReadings
import app.grapheneos.backup.ui.choose.data.fullInventory
import app.grapheneos.backup.ui.choose.data.inventoryUpdates
import app.grapheneos.backup.ui.choose.data.messagesInventory
import app.grapheneos.backup.ui.choose.data.model.DataSelection
import app.grapheneos.backup.ui.choose.data.sampleConnectionId
import app.grapheneos.backup.ui.choose.screen.model.CategorySummary
import app.grapheneos.backup.ui.choose.screen.model.ChooseUiState
import app.grapheneos.backup.ui.choose.screen.model.MessagesCallsIncluded
import dev.mokkery.answering.returns
import dev.mokkery.answering.sequentiallyReturns
import dev.mokkery.every
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.spy
import kotlin.test.assertIs
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope

internal val smsOnlySummary = CategorySummary.MessagesCalls(
    smsCount = messagesInventory.smsCount,
    callCount = messagesInventory.callCount,
    included = MessagesCallsIncluded.SMS,
    sizeBytes = messagesInventory.smsBytes + messagesInventory.attachmentBytes,
)

internal fun createChooseViewModel(
    dispatcher: CoroutineDispatcher,
    inventory: ReceiveChannel<List<CategoryInventory>> = inventoryUpdates(),
    inventoryAfterRetry: ReceiveChannel<List<CategoryInventory>> = inventoryUpdates(),
    freeSpace: ReceiveChannel<Long> = freeSpaceReadings(),
    selectionRepository: SelectionRepository = spy<SelectionRepository>(SelectionRepositoryImpl()),
): ChooseViewModel {
    val inventorySource = mock<InventorySource> {
        every { observeInventory() } sequentiallyReturns listOf(
            inventory.receiveAsFlow(),
            inventoryAfterRetry.receiveAsFlow(),
        )
    }
    val freeSpaceSource = mock<FreeSpaceSource> {
        every { observeFreeSpace() } returns freeSpace.receiveAsFlow()
    }

    return ChooseViewModel(
        connectionId = sampleConnectionId,
        inventorySource = inventorySource,
        freeSpaceSource = freeSpaceSource,
        selectionRepository = selectionRepository,
        reducer = ChooseReducerImpl(),
        mainDispatcher = dispatcher,
    )
}

internal fun selectionRepositoryOf(selection: ReceiveChannel<DataSelection>): SelectionRepository {
    return mock<SelectionRepository> {
        every { observeSelection(connectionId = sampleConnectionId) } returns
            selection.receiveAsFlow()
        every { dropMissingItems(connectionId = any(), counted = any()) } returns Unit
    }
}

internal fun countedWith(selection: DataSelection): ChooseUiState.Choosing {
    val reducer = ChooseReducerImpl()
    val state = reducer.onInventoryChange(
        state = reducer.initialState(),
        counted = fullInventory,
        selection = selection,
    )

    return assertIs<ChooseUiState.Choosing>(value = state)
}

internal fun ChooseViewModel.choosing(): ChooseUiState.Choosing {
    return assertIs<ChooseUiState.Choosing>(value = uiState.value)
}

internal fun ChooseUiState.Choosing.messagesSummary(): CategorySummary? {
    val row = categories.first { row -> row.category == DataCategory.MESSAGES_CALLS }

    return row.summary
}

internal fun ChooseViewModel.switchOffEveryCategory() {
    DataCategory.entries.forEach { category ->
        onCategoryCheckedChange(category = category, checked = false)
    }
}

internal fun TestScope.showScreen(
    viewModel: ChooseViewModel,
    dispatcher: CoroutineDispatcher,
): Job {
    return backgroundScope.launch(dispatcher) {
        viewModel.uiState.collect()
    }
}
