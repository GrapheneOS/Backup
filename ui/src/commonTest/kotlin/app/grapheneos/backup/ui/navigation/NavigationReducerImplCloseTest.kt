package app.grapheneos.backup.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlin.test.Test
import kotlin.test.assertEquals

internal class NavigationReducerImplCloseTest {
    private val reducer: NavigationReducer = NavigationReducerImpl()

    @Test
    fun close_fromShown_showsScreenBelow() {
        val backStack = mutableListOf<NavKey>(BackupNavKey.Start, TestNavKey)

        reducer.close(
            backStack = backStack,
            from = TestNavKey,
        )

        assertEquals(
            expected = listOf<NavKey>(BackupNavKey.Start),
            actual = backStack,
        )
    }

    @Test
    fun close_fromCoveredDestination_keepsBackStack() {
        val backStack = mutableListOf<NavKey>(BackupNavKey.Start, TestNavKey, SecondTestNavKey)

        reducer.close(
            backStack = backStack,
            from = TestNavKey,
        )

        assertEquals(
            expected = listOf<NavKey>(BackupNavKey.Start, TestNavKey, SecondTestNavKey),
            actual = backStack,
        )
    }

    @Test
    fun close_rootOnly_keepsRoot() {
        val backStack = mutableListOf<NavKey>(BackupNavKey.Start)

        reducer.close(
            backStack = backStack,
            from = BackupNavKey.Start,
        )

        assertEquals(
            expected = listOf<NavKey>(BackupNavKey.Start),
            actual = backStack,
        )
    }
}
