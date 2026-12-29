package app.grapheneos.backup.ui.choose.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.grapheneos.backup.source.d2d.data.InventorySource
import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.source.d2d.data.model.InventoryReadException
import app.grapheneos.backup.source.d2d.data.model.PhoneDisconnectedException
import app.grapheneos.backup.ui.choose.data.FreeSpaceSource
import app.grapheneos.backup.ui.choose.data.SelectionRepository
import app.grapheneos.backup.ui.choose.screen.model.ChooseEffect
import app.grapheneos.backup.ui.choose.screen.model.ChooseUiState
import app.grapheneos.backup.ui.navigation.ConnectionId
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal interface ChooseScreenModel {
    val uiState: StateFlow<ChooseUiState>
    val effects: Flow<ChooseEffect>

    fun onCategoryCheckedChange(category: DataCategory, checked: Boolean)
    fun onStartTransferClick()
    fun onTryAgainClick()
}

internal class ChooseViewModel(
    private val connectionId: ConnectionId,
    private val inventorySource: InventorySource,
    private val freeSpaceSource: FreeSpaceSource,
    private val selectionRepository: SelectionRepository,
    private val reducer: ChooseReducer,
    private val mainDispatcher: CoroutineDispatcher,
) : ViewModel(),
    ChooseScreenModel {

    private val _uiState = MutableStateFlow(reducer.initialState())
    override val uiState: StateFlow<ChooseUiState> = _uiState.asStateFlow()

    private val _effects = Channel<ChooseEffect>(Channel.BUFFERED)
    override val effects: Flow<ChooseEffect> = _effects.receiveAsFlow()

    private val inventoryAttempts = MutableStateFlow(1)

    init {
        viewModelScope.launch(mainDispatcher) {
            inventoryAttempts.collectLatest { collectInventory() }
        }

        // The source reads the free space once, so ask again each time the user returns here.
        viewModelScope.launch(mainDispatcher) {
            _uiState.subscriptionCount
                .map { count -> count > 0 }
                .distinctUntilChanged()
                .collectLatest { hasSubscribers ->
                    if (hasSubscribers) {
                        freeSpaceSource.observeFreeSpace().collect { bytes ->
                            _uiState.update { current ->
                                reducer.onFreeSpaceChange(state = current, freeBytes = bytes)
                            }
                        }
                    }
                }
        }
    }

    override fun onCategoryCheckedChange(category: DataCategory, checked: Boolean) {
        selectionRepository.setCategoryChecked(
            connectionId = connectionId,
            category = category,
            checked = checked,
        )
    }

    override fun onStartTransferClick() {
        val current = _uiState.value

        if (current is ChooseUiState.Choosing && current.canStartTransfer) {
            _effects.trySend(ChooseEffect.StartTransfer)
        }
    }

    override fun onTryAgainClick() {
        inventoryAttempts.update { attempts -> attempts + 1 }
    }

    override fun onCleared() {
        selectionRepository.clearSelection(connectionId = connectionId)
    }

    private suspend fun collectInventory() {
        combine(
            flow = inventorySource.observeInventory()
                // Before combine, so the screen doesn't briefly show the new inventory with the old
                // selection, such as "0 of 1 folders" when the selected folder is gone.
                .onEach { counted ->
                    selectionRepository.dropMissingItems(
                        connectionId = connectionId,
                        counted = counted,
                    )
                }
                // combine waits for both flows, so start with an empty list: the switches then react
                // before the other phone has counted anything.
                .onStart { emit(emptyList()) },
            flow2 = selectionRepository.observeSelection(connectionId = connectionId),
            transform = ::Pair,
        ).catch { cause ->
            when (cause) {
                is InventoryReadException -> {
                    _uiState.update { current -> reducer.onInventoryFailed(state = current) }
                }

                is PhoneDisconnectedException -> {
                    _uiState.update { current -> reducer.onPhoneDisconnected(state = current) }
                    _effects.send(ChooseEffect.PhoneDisconnected)
                }

                else -> throw cause
            }
        }.collect { (counted, selection) ->
            _uiState.update { current ->
                reducer.onInventoryChange(
                    state = current,
                    counted = counted,
                    selection = selection,
                )
            }
        }
    }
}
