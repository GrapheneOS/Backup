package app.grapheneos.backup.ui.choose.screen

import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.ui.choose.data.FULL_INVENTORY_BYTES
import app.grapheneos.backup.ui.choose.data.fullInventory
import app.grapheneos.backup.ui.choose.data.model.DataSelection
import app.grapheneos.backup.ui.choose.screen.model.CategoryUiModel
import app.grapheneos.backup.ui.choose.screen.model.ChooseUiState
import app.grapheneos.backup.ui.choose.screen.model.StorageSelection
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

internal class ChooseReducerImplTest {
    private val reducer = ChooseReducerImpl()

    private val stateWithFullInventory = assertIs<ChooseUiState.Choosing>(
        value = reducer.onInventoryChange(
            state = reducer.initialState(),
            counted = fullInventory,
            selection = DataSelection(),
        ),
    )

    @Test
    fun initialState_showsEveryCategoryAsCounting() {
        val state = assertIs<ChooseUiState.Choosing>(value = reducer.initialState())

        assertEquals(
            expected = List(size = DataCategory.entries.size) { null },
            actual = state.categories.map(CategoryUiModel::summary),
        )
    }

    @Test
    fun onInventoryChange_everyCategoryOff_cannotStart() {
        val state = reducer.onInventoryChange(
            state = stateWithFullInventory,
            counted = fullInventory,
            selection = DataSelection(checkedCategories = emptySet()),
        )

        assertFalse(actual = assertIs<ChooseUiState.Choosing>(value = state).canStartTransfer)
    }

    @Test
    fun onFreeSpaceChange_aboveSelection_showsSelectedShare() {
        val state = reducer.onFreeSpaceChange(state = stateWithFullInventory, freeBytes = 64_000)

        assertEquals(
            expected = StorageSelection.Selected(
                bytes = FULL_INVENTORY_BYTES,
                freeSpaceFraction = 0.25f,
            ),
            actual = assertIs<ChooseUiState.Choosing>(value = state).storage.selection,
        )
    }

    @Test
    fun onFreeSpaceChange_belowSelection_fillsTheWholeBar() {
        val state = reducer.onFreeSpaceChange(state = stateWithFullInventory, freeBytes = 8_000)

        assertEquals(
            expected = StorageSelection.Selected(
                bytes = FULL_INVENTORY_BYTES,
                freeSpaceFraction = 1f,
            ),
            actual = assertIs<ChooseUiState.Choosing>(value = state).storage.selection,
        )
    }

    @Test
    fun onFreeSpaceChange_noneLeft_fillsTheWholeBar() {
        val state = reducer.onFreeSpaceChange(state = stateWithFullInventory, freeBytes = 0)

        assertEquals(
            expected = StorageSelection.Selected(
                bytes = FULL_INVENTORY_BYTES,
                freeSpaceFraction = 1f,
            ),
            actual = assertIs<ChooseUiState.Choosing>(value = state).storage.selection,
        )
    }

    @Test
    fun onPhoneDisconnected_choosing_keepsWhatItShows() {
        val state = reducer.onPhoneDisconnected(state = stateWithFullInventory)

        assertEquals(
            expected = stateWithFullInventory.copy(connected = false),
            actual = state,
        )
    }

    @Test
    fun onInventoryChange_disconnected_staysDisconnected() {
        val state = reducer.onInventoryChange(
            state = reducer.onPhoneDisconnected(state = stateWithFullInventory),
            counted = fullInventory,
            selection = DataSelection(),
        )

        assertFalse(actual = assertIs<ChooseUiState.Choosing>(value = state).connected)
    }

    @Test
    fun onFreeSpaceChange_disconnected_staysDisconnected() {
        val state = reducer.onFreeSpaceChange(
            state = reducer.onPhoneDisconnected(state = stateWithFullInventory),
            freeBytes = 64_000,
        )

        assertFalse(actual = assertIs<ChooseUiState.Choosing>(value = state).connected)
    }

    @Test
    fun onInventoryFailed_freeSpaceKnown_keepsFreeSpace() {
        val state = reducer.onInventoryFailed(
            state = reducer.onFreeSpaceChange(state = stateWithFullInventory, freeBytes = 64_000),
        )

        assertEquals(
            expected = ChooseUiState.InventoryFailed(freeBytes = 64_000),
            actual = state,
        )
    }

    @Test
    fun onFreeSpaceChange_inventoryFailed_updatesFreeSpace() {
        val state = reducer.onFreeSpaceChange(
            state = ChooseUiState.InventoryFailed(freeBytes = null),
            freeBytes = 64_000,
        )

        assertEquals(
            expected = ChooseUiState.InventoryFailed(freeBytes = 64_000),
            actual = state,
        )
    }

    @Test
    fun onInventoryChange_inventoryFailed_returnsToChoosing() {
        val state = reducer.onInventoryChange(
            state = ChooseUiState.InventoryFailed(freeBytes = null),
            counted = fullInventory,
            selection = DataSelection(),
        )

        assertTrue(actual = assertIs<ChooseUiState.Choosing>(value = state).connected)
    }

    @Test
    fun onInventoryChange_inventoryFailed_keepsFreeSpace() {
        val state = reducer.onInventoryChange(
            state = ChooseUiState.InventoryFailed(freeBytes = 64_000),
            counted = fullInventory,
            selection = DataSelection(),
        )

        assertEquals(
            expected = 64_000L,
            actual = assertIs<ChooseUiState.Choosing>(value = state).storage.freeBytes,
        )
    }

    @Test
    fun onPhoneDisconnected_inventoryFailed_staysFailed() {
        val failed = ChooseUiState.InventoryFailed(freeBytes = 64_000)

        assertEquals(expected = failed, actual = reducer.onPhoneDisconnected(state = failed))
    }
}
