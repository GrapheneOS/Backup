package app.grapheneos.backup.ui.choose.screen

import app.cash.turbine.test
import app.grapheneos.backup.ui.choose.data.contactsInventory
import app.grapheneos.backup.ui.choose.data.fullInventory
import app.grapheneos.backup.ui.choose.data.inventoryUpdates
import app.grapheneos.backup.ui.choose.screen.model.ChooseEffect
import app.grapheneos.backup.ui.testutil.runViewModelTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.runCurrent

internal class ChooseViewModelStartTest {
    @Test
    fun startTransferClick_categorySwitchedOn_sendsStartTransfer(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createChooseViewModel(dispatcher = dispatcher, inventory = inventory)

            inventory.send(fullInventory)
            runCurrent()
            viewModel.onStartTransferClick()

            viewModel.effects.test {
                assertEquals(expected = ChooseEffect.StartTransfer, actual = awaitItem())
            }
        }
    }

    @Test
    fun startTransferClick_categoryBeingCounted_sendsStartTransfer(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createChooseViewModel(dispatcher = dispatcher, inventory = inventory)

            inventory.send(listOf(contactsInventory))
            runCurrent()
            viewModel.onStartTransferClick()

            viewModel.effects.test {
                assertEquals(expected = ChooseEffect.StartTransfer, actual = awaitItem())
            }
        }
    }

    @Test
    fun startTransferClick_everyCategorySwitchedOff_sendsNoEffect(): TestResult {
        return runViewModelTest { dispatcher ->
            val viewModel = createChooseViewModel(dispatcher = dispatcher)

            viewModel.switchOffEveryCategory()
            runCurrent()
            viewModel.onStartTransferClick()

            viewModel.effects.test {
                expectNoEvents()
            }
        }
    }
}
