package app.grapheneos.backup.source.d2d.data

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest

internal class InventorySourceImplTest {
    @Test
    fun observeInventory_withoutUsbLink_countsNothing() {
        runTest {
            val inventories = InventorySourceImpl().observeInventory().toList()

            assertEquals(expected = listOf(emptyList()), actual = inventories)
        }
    }
}
