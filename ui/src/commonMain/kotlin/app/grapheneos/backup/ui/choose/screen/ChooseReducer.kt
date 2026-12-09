package app.grapheneos.backup.ui.choose.screen

import app.grapheneos.backup.source.d2d.data.model.CategoryInventory
import app.grapheneos.backup.ui.choose.data.model.DataSelection
import app.grapheneos.backup.ui.choose.screen.model.ChooseUiState

internal interface ChooseReducer {
    fun initialState(): ChooseUiState

    /** [counted] leaves out the categories still being counted. */
    fun onInventoryChange(
        state: ChooseUiState,
        counted: List<CategoryInventory>,
        selection: DataSelection,
    ): ChooseUiState

    fun onFreeSpaceChange(
        state: ChooseUiState,
        freeBytes: Long,
    ): ChooseUiState

    fun onInventoryFailed(state: ChooseUiState): ChooseUiState

    fun onPhoneDisconnected(state: ChooseUiState): ChooseUiState
}

internal class ChooseReducerImpl : ChooseReducer {
    override fun initialState(): ChooseUiState {
        return choosingOf(
            counted = emptyList(),
            selection = DataSelection(),
            freeBytes = null,
            connected = true,
        )
    }

    override fun onInventoryChange(
        state: ChooseUiState,
        counted: List<CategoryInventory>,
        selection: DataSelection,
    ): ChooseUiState {
        return choosingOf(
            counted = counted,
            selection = selection,
            freeBytes = state.freeBytes(),
            connected = when (state) {
                is ChooseUiState.Choosing -> state.connected
                is ChooseUiState.InventoryFailed -> true
            },
        )
    }

    override fun onFreeSpaceChange(
        state: ChooseUiState,
        freeBytes: Long,
    ): ChooseUiState {
        return when (state) {
            is ChooseUiState.Choosing -> {
                state.copy(
                    storage = storageOf(categories = state.categories, freeBytes = freeBytes),
                )
            }

            is ChooseUiState.InventoryFailed -> state.copy(freeBytes = freeBytes)
        }
    }

    override fun onInventoryFailed(state: ChooseUiState): ChooseUiState {
        return ChooseUiState.InventoryFailed(freeBytes = state.freeBytes())
    }

    override fun onPhoneDisconnected(state: ChooseUiState): ChooseUiState {
        return when (state) {
            is ChooseUiState.Choosing -> state.copy(connected = false)
            is ChooseUiState.InventoryFailed -> state
        }
    }
}

private fun choosingOf(
    counted: List<CategoryInventory>,
    selection: DataSelection,
    freeBytes: Long?,
    connected: Boolean,
): ChooseUiState.Choosing {
    val categories = categoriesOf(counted = counted, selection = selection)

    return ChooseUiState.Choosing(
        categories = categories,
        storage = storageOf(categories = categories, freeBytes = freeBytes),
        connected = connected,
    )
}

private fun ChooseUiState.freeBytes(): Long? {
    return when (this) {
        is ChooseUiState.Choosing -> storage.freeBytes
        is ChooseUiState.InventoryFailed -> freeBytes
    }
}
