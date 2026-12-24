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
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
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

    private var supportedGroups: Set<SettingsGroup>? = null

    private var selection: ItemSelection<SettingsGroup> = ItemSelection.Everything

    init {
        // Both start without waiting for the dispatcher, so an inventory that is already counted
        // shows from the first frame. combine() can't replace them: it collects in coroutines that
        // do wait, so the groups would appear a few frames after the screen opens.
        viewModelScope.launch(
            context = mainDispatcher,
            start = CoroutineStart.UNDISPATCHED,
        ) {
            selectionRepository.observeSelection(connectionId = connectionId)
                .collect { current ->
                    selection = current.settingsToCopy()
                    updateUiState()
                }
        }

        viewModelScope.launch(
            context = mainDispatcher,
            start = CoroutineStart.UNDISPATCHED,
        ) {
            inventorySource.observeInventory()
                .catch { cause ->
                    when (cause) {
                        is InventoryReadException -> {
                            _effects.send(SettingsEffect.InventoryFailed)
                        }

                        is PhoneDisconnectedException -> {
                            _effects.send(SettingsEffect.PhoneDisconnected)
                        }

                        else -> throw cause
                    }
                }
                .collect { counted ->
                    supportedGroups = supportedGroupsOf(counted = counted)
                    updateUiState()
                }
        }
    }

    override fun onGroupCheckedChange(group: SettingsGroup, checked: Boolean) {
        val groups = supportedGroups.orEmpty()

        if (groups.isNotEmpty()) {
            selectionRepository.setSettingsGroupChecked(
                connectionId = connectionId,
                group = group,
                checked = checked,
                supportedGroups = groups,
            )
        }
    }

    private fun updateUiState() {
        _uiState.update {
            settingsUiStateOf(supportedGroups = supportedGroups, selection = selection)
        }
    }
}

// The list leaves out the categories the other phone is still counting.
private fun supportedGroupsOf(counted: List<CategoryInventory>): Set<SettingsGroup>? {
    return counted
        .filterIsInstance<CategoryInventory.Settings>()
        .firstOrNull()
        ?.groupBytes
        ?.keys
}

private fun settingsUiStateOf(
    supportedGroups: Set<SettingsGroup>?,
    selection: ItemSelection<SettingsGroup>,
): SettingsUiState {
    return when (supportedGroups) {
        null -> SettingsUiState.Counting

        else -> {
            SettingsUiState.Counted(
                groups = SettingsGroup.entries
                    .filter { group -> group in supportedGroups }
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
