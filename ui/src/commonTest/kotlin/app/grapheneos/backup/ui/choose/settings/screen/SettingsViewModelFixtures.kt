package app.grapheneos.backup.ui.choose.settings.screen

import app.grapheneos.backup.source.d2d.data.InventorySource
import app.grapheneos.backup.source.d2d.data.model.CategoryInventory
import app.grapheneos.backup.source.d2d.data.model.SettingsGroup
import app.grapheneos.backup.ui.choose.data.SelectionRepository
import app.grapheneos.backup.ui.choose.data.SelectionRepositoryImpl
import app.grapheneos.backup.ui.choose.data.inventoryUpdates
import app.grapheneos.backup.ui.choose.data.sampleConnectionId
import app.grapheneos.backup.ui.choose.settings.screen.model.SettingsGroupUiModel
import app.grapheneos.backup.ui.choose.settings.screen.model.SettingsUiState
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.mock
import dev.mokkery.spy
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.flow.receiveAsFlow

internal fun createSettingsViewModel(
    dispatcher: CoroutineDispatcher,
    inventory: ReceiveChannel<List<CategoryInventory>> = inventoryUpdates(),
    selectionRepository: SelectionRepository = spy<SelectionRepository>(SelectionRepositoryImpl()),
): SettingsViewModel {
    val inventorySource = mock<InventorySource> {
        every { observeInventory() } returns inventory.receiveAsFlow()
    }

    return SettingsViewModel(
        connectionId = sampleConnectionId,
        inventorySource = inventorySource,
        selectionRepository = selectionRepository,
        mainDispatcher = dispatcher,
    )
}

internal val everyGroupChecked = settingsWith(appearanceChecked = true, textSizeChecked = true)

internal val everyGroupUnchecked = settingsWith(appearanceChecked = false, textSizeChecked = false)

internal val onlyTextSizeChecked = settingsWith(appearanceChecked = false, textSizeChecked = true)

internal val onlyAppearanceSupported = listOf(
    CategoryInventory.Settings(
        groupBytes = mapOf(SettingsGroup.APPEARANCE to 600L),
    ),
)

internal fun settingsWith(
    appearanceChecked: Boolean,
    textSizeChecked: Boolean,
): SettingsUiState.Counted {
    return SettingsUiState.Counted(
        groups = persistentListOf(
            SettingsGroupUiModel(group = SettingsGroup.APPEARANCE, checked = appearanceChecked),
            SettingsGroupUiModel(group = SettingsGroup.TEXT_SIZE, checked = textSizeChecked),
        ),
    )
}
