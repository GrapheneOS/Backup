package app.grapheneos.backup.source.d2d.data

import app.cash.turbine.test
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest

internal class InventorySourceImplTest {
    @Test
    fun observeInventory_withoutUsbLink_countsNothing() {
        runTest {
            InventorySourceImpl().observeInventory().test {
                assertEquals(expected = emptyList(), actual = awaitItem())
            }
        }
    }

    @Test
    fun observeInventory_withoutUsbLink_staysOpen() {
        runTest {
            InventorySourceImpl().observeInventory().test {
                skipItems(count = 1)

                expectNoEvents()
            }
        }
    }
}
