package app.grapheneos.backup.ui.choose.data

import app.cash.turbine.test
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.minutes
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.runTest

internal class FreeSpaceSourceTest {
    @Test
    fun observeFreeSpace_collected_readsFreeSpace(): TestResult {
        return runTest {
            val source = FreeSpaceSourceImpl(
                ioDispatcher = StandardTestDispatcher(scheduler = testScheduler),
                readFreeSpace = { FEW_FREE_BYTES },
            )

            source.observeFreeSpace().test {
                assertEquals(expected = FEW_FREE_BYTES, actual = awaitItem())
            }
        }
    }

    @Test
    fun observeFreeSpace_spaceFreed_readsItAgain(): TestResult {
        return runTest {
            var freeBytes = FEW_FREE_BYTES
            val source = FreeSpaceSourceImpl(
                ioDispatcher = StandardTestDispatcher(scheduler = testScheduler),
                readFreeSpace = { freeBytes },
            )

            source.observeFreeSpace().test {
                awaitItem()

                freeBytes = MANY_FREE_BYTES

                assertEquals(expected = MANY_FREE_BYTES, actual = awaitItem())
            }
        }
    }

    @Test
    fun observeFreeSpace_spaceUnchanged_emitsOnce(): TestResult {
        return runTest {
            val source = FreeSpaceSourceImpl(
                ioDispatcher = StandardTestDispatcher(scheduler = testScheduler),
                readFreeSpace = { FEW_FREE_BYTES },
            )

            source.observeFreeSpace().test {
                awaitItem()

                testScheduler.advanceTimeBy(delayTime = 1.minutes)

                expectNoEvents()
            }
        }
    }

    @Test
    fun observeFreeSpace_platformCannotTell_emitsNothing(): TestResult {
        return runTest {
            val source = FreeSpaceSourceImpl(
                ioDispatcher = StandardTestDispatcher(scheduler = testScheduler),
                readFreeSpace = { null },
            )

            source.observeFreeSpace().test {
                awaitComplete()
            }
        }
    }

    private companion object {
        private const val FEW_FREE_BYTES = 10_000L
        private const val MANY_FREE_BYTES = 500_000L
    }
}
