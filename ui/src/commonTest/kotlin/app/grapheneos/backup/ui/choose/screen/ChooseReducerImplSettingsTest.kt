package app.grapheneos.backup.ui.choose.screen

import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.source.d2d.data.model.SettingsGroup
import app.grapheneos.backup.ui.choose.data.FULL_INVENTORY_BYTES
import app.grapheneos.backup.ui.choose.data.everyCategoryButSettings
import app.grapheneos.backup.ui.choose.data.fullInventory
import app.grapheneos.backup.ui.choose.data.model.DataSelection
import app.grapheneos.backup.ui.choose.data.model.ItemSelection
import app.grapheneos.backup.ui.choose.data.onlyTextSize
import app.grapheneos.backup.ui.choose.data.settingsInventory
import app.grapheneos.backup.ui.choose.screen.model.CategorySummary
import app.grapheneos.backup.ui.choose.screen.model.ChooseUiState
import app.grapheneos.backup.ui.choose.screen.model.StorageSelection
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

internal class ChooseReducerImplSettingsTest {
    private val reducer = ChooseReducerImpl()

    @Test
    fun onInventoryChange_groupOff_summarizesSelectedGroups() {
        val state = countedWith(selection = DataSelection(settings = onlyTextSize))

        assertEquals(expected = textSizeSummary, actual = state.settingsSummary())
    }

    @Test
    fun onInventoryChange_groupOff_leavesItsSizeOutOfStorage() {
        val state = countedWith(selection = DataSelection(settings = onlyTextSize))
        val appearanceBytes = settingsInventory.groupBytes.getValue(SettingsGroup.APPEARANCE)

        assertEquals(
            expected = StorageSelection.Selected(
                bytes = FULL_INVENTORY_BYTES - appearanceBytes,
                freeSpaceFraction = null,
            ),
            actual = state.storage.selection,
        )
    }

    @Test
    fun onInventoryChange_categoryOffWithGroupOff_keepsSummaryOfSelectedGroups() {
        val state = countedWith(
            selection = DataSelection(
                checkedCategories = everyCategoryButSettings,
                settings = onlyTextSize,
            ),
        )

        assertEquals(expected = textSizeSummary, actual = state.settingsSummary())
    }

    @Test
    fun onInventoryChange_everyGroupOff_summarizesEveryGroup() {
        val state = countedWith(
            selection = DataSelection(
                checkedCategories = everyCategoryButSettings,
                settings = ItemSelection.Only(items = emptySet()),
            ),
        )

        assertEquals(
            expected = CategorySummary.Settings(
                groupCount = settingsInventory.groupBytes.size,
                selectedGroupCount = settingsInventory.groupBytes.size,
                sizeBytes = settingsInventory.sizeBytes,
            ),
            actual = state.settingsSummary(),
        )
    }

    private fun countedWith(selection: DataSelection): ChooseUiState.Choosing {
        val state = reducer.onInventoryChange(
            state = reducer.initialState(),
            counted = fullInventory,
            selection = selection,
        )

        return assertIs<ChooseUiState.Choosing>(value = state)
    }

    private fun ChooseUiState.Choosing.settingsSummary(): CategorySummary? {
        val row = categories.first { row -> row.category == DataCategory.SETTINGS }

        return row.summary
    }

    private companion object {
        val textSizeSummary = CategorySummary.Settings(
            groupCount = settingsInventory.groupBytes.size,
            selectedGroupCount = 1,
            sizeBytes = settingsInventory.groupBytes.getValue(SettingsGroup.TEXT_SIZE),
        )
    }
}
