package app.grapheneos.backup.ui.choose.settings.screen

import app.cash.turbine.test
import app.grapheneos.backup.source.d2d.data.model.CategoryInventory
import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.source.d2d.data.model.InventoryReadException
import app.grapheneos.backup.source.d2d.data.model.PhoneDisconnectedException
import app.grapheneos.backup.source.d2d.data.model.SettingsGroup
import app.grapheneos.backup.ui.choose.category.screen.model.CategoryEffect
import app.grapheneos.backup.ui.choose.data.SelectionRepository
import app.grapheneos.backup.ui.choose.data.SelectionRepositoryImpl
import app.grapheneos.backup.ui.choose.data.contactsInventory
import app.grapheneos.backup.ui.choose.data.fullInventory
import app.grapheneos.backup.ui.choose.data.inventoryUpdates
import app.grapheneos.backup.ui.choose.data.sampleConnectionId
import app.grapheneos.backup.ui.choose.data.settingsInventory
import app.grapheneos.backup.ui.choose.settings.screen.model.SettingsGroupUiModel
import app.grapheneos.backup.ui.choose.settings.screen.model.SettingsUiState
import app.grapheneos.backup.ui.testutil.runViewModelTest
import dev.mokkery.spy
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.runCurrent

internal class SettingsViewModelTest {
    @Test
    fun init_inventoryCounted_startsWithSavedSelection(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val selectionRepository = spy<SelectionRepository>(SelectionRepositoryImpl())
            selectionRepository.uncheckGroup(group = SettingsGroup.APPEARANCE)
            inventory.send(fullInventory)

            val viewModel = createSettingsViewModel(
                dispatcher = dispatcher,
                inventory = inventory,
                selectionRepository = selectionRepository,
            )

            // The screen draws its first frame before the dispatcher runs, so no runCurrent() here.
            assertEquals(expected = onlyTextSizeChecked, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun init_everyGroupOff_showsEveryGroupOff(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val selectionRepository = spy<SelectionRepository>(SelectionRepositoryImpl())
            SettingsGroup.entries.forEach { group ->
                selectionRepository.uncheckGroup(group = group)
            }

            val viewModel = createSettingsViewModel(
                dispatcher = dispatcher,
                inventory = inventory,
                selectionRepository = selectionRepository,
            )
            inventory.send(fullInventory)
            runCurrent()

            assertEquals(expected = everyGroupUnchecked, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun init_categoryOff_showsEveryGroupOff(): TestResult {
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

            assertEquals(expected = everyGroupUnchecked, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun inventory_settingsNotCountedYet_keepsCounting(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createSettingsViewModel(dispatcher = dispatcher, inventory = inventory)

            inventory.send(listOf(contactsInventory))
            runCurrent()

            assertEquals(expected = SettingsUiState.Counting, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun inventory_groupsInOtherOrder_listsThemInFixedOrder(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createSettingsViewModel(dispatcher = dispatcher, inventory = inventory)

            inventory.send(
                listOf(
                    CategoryInventory.Settings(
                        groupBytes = mapOf(
                            SettingsGroup.TEXT_SIZE to 400L,
                            SettingsGroup.APPEARANCE to 600L,
                        ),
                    ),
                ),
            )
            runCurrent()

            assertEquals(expected = everyGroupChecked, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun inventory_oneGroupSupported_listsOnlyIt(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createSettingsViewModel(dispatcher = dispatcher, inventory = inventory)

            inventory.send(onlyAppearanceSupported)
            runCurrent()

            assertEquals(
                expected = SettingsUiState.Counted(
                    groups = persistentListOf(
                        SettingsGroupUiModel(group = SettingsGroup.APPEARANCE, checked = true),
                    ),
                ),
                actual = viewModel.uiState.value,
            )
        }
    }

    @Test
    fun inventory_noGroupSupported_showsNothingSupported(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createSettingsViewModel(dispatcher = dispatcher, inventory = inventory)

            inventory.send(listOf(CategoryInventory.Settings(groupBytes = emptyMap())))
            runCurrent()

            assertEquals(
                expected = SettingsUiState.NothingSupported,
                actual = viewModel.uiState.value,
            )
        }
    }

    @Test
    fun inventory_updatedAfterGroupOff_keepsGroupOff(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createSettingsViewModel(dispatcher = dispatcher, inventory = inventory)
            inventory.send(listOf(settingsInventory))
            runCurrent()
            viewModel.onGroupCheckedChange(group = SettingsGroup.APPEARANCE, checked = false)

            inventory.send(fullInventory)
            runCurrent()

            assertEquals(expected = onlyTextSizeChecked, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun inventory_phoneDisconnected_sendsPhoneDisconnected(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createSettingsViewModel(dispatcher = dispatcher, inventory = inventory)

            inventory.close(cause = PhoneDisconnectedException())

            viewModel.effects.test {
                assertEquals(expected = CategoryEffect.PhoneDisconnected, actual = awaitItem())
            }
        }
    }

    @Test
    fun inventory_readFailed_sendsInventoryFailed(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createSettingsViewModel(dispatcher = dispatcher, inventory = inventory)

            inventory.close(cause = InventoryReadException())

            viewModel.effects.test {
                assertEquals(expected = CategoryEffect.InventoryFailed, actual = awaitItem())
            }
        }
    }

    @Test
    fun inventory_phoneDisconnectedAfterCounted_sendsPhoneDisconnected(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createSettingsViewModel(dispatcher = dispatcher, inventory = inventory)
            inventory.send(fullInventory)
            runCurrent()

            inventory.close(cause = PhoneDisconnectedException())

            viewModel.effects.test {
                assertEquals(expected = CategoryEffect.PhoneDisconnected, actual = awaitItem())
            }
        }
    }

    @Test
    fun inventory_readFailedAfterCounted_sendsInventoryFailed(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createSettingsViewModel(dispatcher = dispatcher, inventory = inventory)
            inventory.send(fullInventory)
            runCurrent()

            inventory.close(cause = InventoryReadException())

            viewModel.effects.test {
                assertEquals(expected = CategoryEffect.InventoryFailed, actual = awaitItem())
            }
        }
    }

    private fun SelectionRepository.uncheckGroup(group: SettingsGroup) {
        setSettingsGroupChecked(
            connectionId = sampleConnectionId,
            group = group,
            checked = false,
            supportedGroups = SettingsGroup.entries.toSet(),
        )
    }
}
