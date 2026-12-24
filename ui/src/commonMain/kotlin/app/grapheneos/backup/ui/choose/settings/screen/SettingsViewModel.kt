package app.grapheneos.backup.ui.choose.settings.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.grapheneos.backup.source.d2d.data.InventorySource
import app.grapheneos.backup.source.d2d.data.model.CategoryInventory
import app.grapheneos.backup.source.d2d.data.model.InventoryReadException
import app.grapheneos.backup.source.d2d.data.model.PhoneDisconnectedException
import app.grapheneos.backup.source.d2d.data.model.SettingsGroup
import app.grapheneos.backup.ui.choose.data.SelectionRepository
import app.grapheneos.backup.ui.choose.data.model.ItemSelection
import app.grapheneos.backup.ui.choose.data.model.includes
import app.grapheneos.backup.ui.choose.data.model.settingsToCopy
import app.grapheneos.backup.ui.choose.settings.screen.model.SettingsEffect
import app.grapheneos.backup.ui.choose.settings.screen.model.SettingsGroupUiModel
import app.grapheneos.backup.ui.choose.settings.screen.model.SettingsUiState
import app.grapheneos.backup.ui.navigation.ConnectionId
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal interface SettingsScreenModel {
    val uiState: StateFlow<SettingsUiState>
    val effects: Flow<SettingsEffect>

    fun onGroupCheckedChange(group: SettingsGroup, checked: Boolean)
}

internal class SettingsViewModel(
    private val connectionId: ConnectionId,
    private val inventorySource: InventorySource,
    private val selectionRepository: SelectionRepository,
    private val mainDispatcher: CoroutineDispatcher,
) : ViewModel(),
    SettingsScreenModel {

    private val _uiState = MutableStateFlow<SettingsUiState>(SettingsUiState.Counting)
    override val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    private val _effects = Channel<SettingsEffect>(Channel.BUFFERED)
    override val effects: Flow<SettingsEffect> = _effects.receiveAsFlow()

    init {
        viewModelScope.launch(mainDispatcher) {
            combine(
                flow = observeInventoryUntilFailure(),
                flow2 = selectionRepository.observeSelection(connectionId = connectionId),
            ) { counted, selection ->
                settingsUiStateOf(counted = counted, selection = selection.settingsToCopy())
            }.collect { state ->
                _uiState.update { state }
            }
        }
    }

    override fun onGroupCheckedChange(group: SettingsGroup, checked: Boolean) {
        val current = _uiState.value

        if (current is SettingsUiState.Counted) {
            selectionRepository.setSettingsGroupChecked(
                connectionId = connectionId,
                group = group,
                checked = checked,
                supportedGroups = current.groups.map(SettingsGroupUiModel::group).toSet(),
            )
        }
    }

    // Ends normally on a failure, so the checkboxes keep reacting until the screen closes.
    private fun observeInventoryUntilFailure(): Flow<List<CategoryInventory>> {
        return inventorySource.observeInventory().catch { cause ->
            when (cause) {
                is InventoryReadException -> _effects.send(SettingsEffect.InventoryFailed)
                is PhoneDisconnectedException -> _effects.send(SettingsEffect.PhoneDisconnected)
                else -> throw cause
            }
        }
    }
}

private fun settingsUiStateOf(
    counted: List<CategoryInventory>,
    selection: ItemSelection<SettingsGroup>,
): SettingsUiState {
    val settings = counted.filterIsInstance<CategoryInventory.Settings>().firstOrNull()

    return when (settings) {
        null -> SettingsUiState.Counting

        else -> {
            SettingsUiState.Counted(
                groups = SettingsGroup.entries
                    .filter { group -> group in settings.groupBytes }
                    .map { group ->
                        SettingsGroupUiModel(
                            group = group,
                            checked = selection.includes(item = group),
                        )
                    }
                    .toPersistentList(),
            )
        }
    }
}
