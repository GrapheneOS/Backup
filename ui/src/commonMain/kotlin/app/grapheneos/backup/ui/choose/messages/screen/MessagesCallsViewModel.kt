package app.grapheneos.backup.ui.choose.messages.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.grapheneos.backup.source.d2d.data.InventorySource
import app.grapheneos.backup.source.d2d.data.model.CategoryInventory
import app.grapheneos.backup.source.d2d.data.model.InventoryReadException
import app.grapheneos.backup.source.d2d.data.model.PhoneDisconnectedException
import app.grapheneos.backup.ui.choose.data.SelectionRepository
import app.grapheneos.backup.ui.choose.data.model.MessagesPart
import app.grapheneos.backup.ui.choose.data.model.MessagesSelection
import app.grapheneos.backup.ui.choose.data.model.messagesToCopy
import app.grapheneos.backup.ui.choose.messages.screen.model.MessagesCallsCounts
import app.grapheneos.backup.ui.choose.messages.screen.model.MessagesCallsEffect
import app.grapheneos.backup.ui.choose.messages.screen.model.MessagesCallsUiState
import app.grapheneos.backup.ui.navigation.ConnectionId
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal interface MessagesCallsScreenModel {
    val uiState: StateFlow<MessagesCallsUiState>
    val effects: Flow<MessagesCallsEffect>

    fun onPartCheckedChange(part: MessagesPart, checked: Boolean)
}

internal class MessagesCallsViewModel(
    private val connectionId: ConnectionId,
    private val inventorySource: InventorySource,
    private val selectionRepository: SelectionRepository,
    private val mainDispatcher: CoroutineDispatcher,
) : ViewModel(),
    MessagesCallsScreenModel {

    private val _uiState = MutableStateFlow(
        messagesCallsUiStateOf(selection = MessagesSelection(), counts = null),
    )
    override val uiState: StateFlow<MessagesCallsUiState> = _uiState.asStateFlow()

    private val _effects = Channel<MessagesCallsEffect>(Channel.BUFFERED)
    override val effects: Flow<MessagesCallsEffect> = _effects.receiveAsFlow()

    init {
        // Starts without waiting for the dispatcher, so the first frame shows the saved selection.
        // Otherwise the screen opens with every switch on, and those saved as off then slide off.
        viewModelScope.launch(
            context = mainDispatcher,
            start = CoroutineStart.UNDISPATCHED,
        ) {
            selectionRepository.observeSelection(connectionId = connectionId)
                .map { selection -> selection.messagesToCopy() }
                .collect { messages ->
                    _uiState.update { current ->
                        messagesCallsUiStateOf(selection = messages, counts = current.counts)
                    }
                }
        }

        viewModelScope.launch(mainDispatcher) {
            inventorySource.observeInventory()
                .catch { cause ->
                    when (cause) {
                        is InventoryReadException -> {
                            _effects.send(MessagesCallsEffect.InventoryFailed)
                        }

                        is PhoneDisconnectedException -> {
                            _effects.send(MessagesCallsEffect.PhoneDisconnected)
                        }

                        else -> throw cause
                    }
                }
                .collect { counted ->
                    _uiState.update { current ->
                        current.copy(counts = messagesCallsCountsOf(counted = counted))
                    }
                }
        }
    }

    override fun onPartCheckedChange(part: MessagesPart, checked: Boolean) {
        selectionRepository.setMessagesPartChecked(
            connectionId = connectionId,
            part = part,
            checked = checked,
        )
    }
}

private fun messagesCallsUiStateOf(
    selection: MessagesSelection,
    counts: MessagesCallsCounts?,
): MessagesCallsUiState {
    return MessagesCallsUiState(
        smsChecked = selection.sms,
        attachmentsChecked = selection.attachments,
        callsChecked = selection.calls,
        counts = counts,
    )
}

// The list leaves out the categories the other phone is still counting.
private fun messagesCallsCountsOf(counted: List<CategoryInventory>): MessagesCallsCounts? {
    return counted
        .filterIsInstance<CategoryInventory.MessagesCalls>()
        .firstOrNull()
        ?.let { messages ->
            MessagesCallsCounts(
                smsCount = messages.smsCount,
                callCount = messages.callCount,
                attachmentBytes = messages.attachmentBytes,
            )
        }
}
