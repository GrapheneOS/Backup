package app.grapheneos.backup.ui.choose.settings.screen

import app.grapheneos.backup.source.d2d.data.model.CategoryInventory
import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.source.d2d.data.model.InventoryReadException
import app.grapheneos.backup.source.d2d.data.model.SettingsGroup
import app.grapheneos.backup.ui.choose.data.SelectionRepository
import app.grapheneos.backup.ui.choose.data.SelectionRepositoryImpl
import app.grapheneos.backup.ui.choose.data.fullInventory
import app.grapheneos.backup.ui.choose.data.inventoryUpdates
import app.grapheneos.backup.ui.choose.data.sampleConnectionId
import app.grapheneos.backup.ui.testutil.runViewModelTest
import dev.mokkery.matcher.any
import dev.mokkery.spy
import dev.mokkery.verify
import dev.mokkery.verify.VerifyMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.runCurrent

internal class SettingsViewModelCheckedChangeTest {
    @Test
    fun groupCheckedChange_off_unchecksGroup(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createSettingsViewModel(dispatcher = dispatcher, inventory = inventory)
            inventory.send(fullInventory)
            runCurrent()

            viewModel.onGroupCheckedChange(group = SettingsGroup.APPEARANCE, checked = false)
            runCurrent()

            assertEquals(expected = onlyTextSizeChecked, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun groupCheckedChange_onAgain_checksGroup(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createSettingsViewModel(dispatcher = dispatcher, inventory = inventory)
            inventory.send(fullInventory)
            runCurrent()

            viewModel.onGroupCheckedChange(group = SettingsGroup.APPEARANCE, checked = false)
            viewModel.onGroupCheckedChange(group = SettingsGroup.APPEARANCE, checked = true)
            runCurrent()

            assertEquals(expected = everyGroupChecked, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun groupCheckedChange_onWhileCategoryOff_checksOnlyThatGroup(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val selectionRepository = spy<SelectionRepository>(SelectionRepositoryImpl())
            selectionRepository.setCategoryChecked(
                connectionId = sampleConnectionId,
                category = DataCategory.SETTINGS,
                checked = false,
            )
            val viewModel = createSettingsViewModel(
                dispatcher = dispatcher,
                inventory = inventory,
                selectionRepository = selectionRepository,
            )
            inventory.send(fullInventory)
            runCurrent()

            viewModel.onGroupCheckedChange(group = SettingsGroup.TEXT_SIZE, checked = true)
            runCurrent()

            assertEquals(expected = onlyTextSizeChecked, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun groupCheckedChange_everyGroupOff_keepsThemUnchecked(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createSettingsViewModel(dispatcher = dispatcher, inventory = inventory)
            inventory.send(fullInventory)
            runCurrent()

            SettingsGroup.entries.forEach { group ->
                viewModel.onGroupCheckedChange(group = group, checked = false)
            }
            runCurrent()

            assertEquals(expected = everyGroupUnchecked, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun groupCheckedChange_oneGroupSupported_passesOnlyItAsSupported(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val selectionRepository = spy<SelectionRepository>(SelectionRepositoryImpl())
            val viewModel = createSettingsViewModel(
                dispatcher = dispatcher,
                inventory = inventory,
                selectionRepository = selectionRepository,
            )
            inventory.send(onlyAppearanceSupported)
            runCurrent()

            viewModel.onGroupCheckedChange(group = SettingsGroup.APPEARANCE, checked = false)

            verify {
                selectionRepository.setSettingsGroupChecked(
                    connectionId = sampleConnectionId,
                    group = SettingsGroup.APPEARANCE,
                    checked = false,
                    supportedGroups = setOf(SettingsGroup.APPEARANCE),
                )
            }
        }
    }

    @Test
    fun groupCheckedChange_whileCounting_changesNothing(): TestResult {
        return runViewModelTest { dispatcher ->
            val selectionRepository = spy<SelectionRepository>(SelectionRepositoryImpl())
            val viewModel = createSettingsViewModel(
                dispatcher = dispatcher,
                selectionRepository = selectionRepository,
            )

            viewModel.onGroupCheckedChange(group = SettingsGroup.APPEARANCE, checked = false)

            verify(mode = VerifyMode.not) {
                selectionRepository.setSettingsGroupChecked(
                    connectionId = any(),
                    group = any(),
                    checked = any(),
                    supportedGroups = any(),
                )
            }
        }
    }

    @Test
    fun groupCheckedChange_noGroupSupported_changesNothing(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val selectionRepository = spy<SelectionRepository>(SelectionRepositoryImpl())
            val viewModel = createSettingsViewModel(
                dispatcher = dispatcher,
                inventory = inventory,
                selectionRepository = selectionRepository,
            )
            inventory.send(listOf(CategoryInventory.Settings(groupBytes = emptyMap())))
            runCurrent()

            viewModel.onGroupCheckedChange(group = SettingsGroup.APPEARANCE, checked = false)

            verify(mode = VerifyMode.not) {
                selectionRepository.setSettingsGroupChecked(
                    connectionId = any(),
                    group = any(),
                    checked = any(),
                    supportedGroups = any(),
                )
            }
        }
    }

    @Test
    fun groupCheckedChange_afterReadFailed_unchecksGroup(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createSettingsViewModel(dispatcher = dispatcher, inventory = inventory)
            inventory.send(fullInventory)
            inventory.close(cause = InventoryReadException())
            runCurrent()

            viewModel.onGroupCheckedChange(group = SettingsGroup.APPEARANCE, checked = false)
            runCurrent()

            assertEquals(expected = onlyTextSizeChecked, actual = viewModel.uiState.value)
        }
    }
}
