package app.grapheneos.backup.ui.navigation

import androidx.navigation3.runtime.NavKey
import dev.mokkery.spy
import dev.mokkery.verify
import dev.mokkery.verify.VerifyMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

internal class NavigationReducerImplTest {
    private val reducer: NavigationReducer = NavigationReducerImpl()

    @Test
    fun push_newDestination_appendsIt() {
        val backStack = mutableListOf<NavKey>(BackupNavKey.Start)

        reducer.push(
            backStack = backStack,
            from = BackupNavKey.Start,
            destination = TestNavKey,
        )

        assertEquals(
            expected = listOf<NavKey>(BackupNavKey.Start, TestNavKey),
            actual = backStack,
        )
    }

    @Test
    fun push_destinationOnTop_keepsBackStack() {
        val backStack = mutableListOf<NavKey>(BackupNavKey.Start, TestNavKey)

        reducer.push(
            backStack = backStack,
            from = TestNavKey,
            destination = TestNavKey,
        )

        assertEquals(
            expected = listOf<NavKey>(BackupNavKey.Start, TestNavKey),
            actual = backStack,
        )
    }

    @Test
    fun push_fromCoveredDestination_keepsBackStack() {
        val backStack = mutableListOf<NavKey>(BackupNavKey.Start, TestNavKey)

        reducer.push(
            backStack = backStack,
            from = BackupNavKey.Start,
            destination = SecondTestNavKey,
        )

        assertEquals(
            expected = listOf<NavKey>(BackupNavKey.Start, TestNavKey),
            actual = backStack,
        )
    }

    @Test
    fun pop_severalEntries_removesTop() {
        val backStack = mutableListOf<NavKey>(BackupNavKey.Start, TestNavKey)

        reducer.pop(backStack = backStack)

        assertEquals(
            expected = listOf<NavKey>(BackupNavKey.Start),
            actual = backStack,
        )
    }

    @Test
    fun pop_severalEntries_returnsTrue() {
        val backStack = mutableListOf<NavKey>(BackupNavKey.Start, TestNavKey)

        val handled = reducer.pop(backStack = backStack)

        assertTrue(handled)
    }

    @Test
    fun pop_rootOnly_keepsRoot() {
        val backStack = mutableListOf<NavKey>(BackupNavKey.Start)

        reducer.pop(backStack = backStack)

        assertEquals(
            expected = listOf<NavKey>(BackupNavKey.Start),
            actual = backStack,
        )
    }

    @Test
    fun pop_rootOnly_returnsFalse() {
        val backStack = mutableListOf<NavKey>(BackupNavKey.Start)

        val handled = reducer.pop(backStack = backStack)

        assertFalse(handled)
    }

    @Test
    fun replaceTop_severalEntries_replacesOnlyTop() {
        val backStack = mutableListOf<NavKey>(BackupNavKey.Start, TestNavKey)

        reducer.replaceTop(
            backStack = backStack,
            from = TestNavKey,
            destination = SecondTestNavKey,
        )

        assertEquals(
            expected = listOf<NavKey>(BackupNavKey.Start, SecondTestNavKey),
            actual = backStack,
        )
    }

    @Test
    fun replaceTop_fromRemovedDestination_keepsBackStack() {
        val backStack = mutableListOf<NavKey>(BackupNavKey.Start)

        reducer.replaceTop(
            backStack = backStack,
            from = TestNavKey,
            destination = SecondTestNavKey,
        )

        assertEquals(
            expected = listOf<NavKey>(BackupNavKey.Start),
            actual = backStack,
        )
    }

    @Test
    fun reset_otherDestinations_replacesBackStack() {
        val backStack = mutableListOf<NavKey>(BackupNavKey.Start, TestNavKey)

        reducer.reset(
            backStack = backStack,
            destinations = listOf(BackupNavKey.Start, SecondTestNavKey),
        )

        assertEquals(
            expected = listOf<NavKey>(BackupNavKey.Start, SecondTestNavKey),
            actual = backStack,
        )
    }

    @Test
    fun reset_sameDestinations_leavesBackStackUntouched() {
        val backStack = spy<MutableList<NavKey>>(
            obj = mutableListOf(BackupNavKey.Start, TestNavKey),
        )

        reducer.reset(
            backStack = backStack,
            destinations = listOf(BackupNavKey.Start, TestNavKey),
        )

        verify(mode = VerifyMode.not) {
            backStack.clear()
        }
    }

    @Test
    fun reset_noDestinations_keepsBackStack() {
        val backStack = mutableListOf<NavKey>(BackupNavKey.Start, TestNavKey)

        reducer.reset(
            backStack = backStack,
            destinations = emptyList(),
        )

        assertEquals(
            expected = listOf<NavKey>(BackupNavKey.Start, TestNavKey),
            actual = backStack,
        )
    }
}
