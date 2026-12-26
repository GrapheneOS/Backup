package app.grapheneos.backup.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlin.test.Test
import kotlin.test.assertEquals

internal class NavigationReducerImplReplaceDownToTest {
    private val reducer: NavigationReducer = NavigationReducerImpl()

    @Test
    fun replaceDownTo_bottomBelowShown_replacesEveryScreenFromBottom() {
        val backStack = mutableListOf<NavKey>(BackupNavKey.Start, TestNavKey, SecondTestNavKey)

        reducer.replaceDownTo(
            backStack = backStack,
            from = SecondTestNavKey,
            bottom = TestNavKey,
            destination = ReplacementTestNavKey,
        )

        assertEquals(
            expected = listOf<NavKey>(BackupNavKey.Start, ReplacementTestNavKey),
            actual = backStack,
        )
    }

    @Test
    fun replaceDownTo_bottomFirst_replacesWholeBackStack() {
        val backStack = mutableListOf<NavKey>(TestNavKey, SecondTestNavKey)

        reducer.replaceDownTo(
            backStack = backStack,
            from = SecondTestNavKey,
            bottom = TestNavKey,
            destination = ReplacementTestNavKey,
        )

        assertEquals(
            expected = listOf<NavKey>(ReplacementTestNavKey),
            actual = backStack,
        )
    }

    @Test
    fun replaceDownTo_fromCoveredDestination_keepsBackStack() {
        val backStack = mutableListOf<NavKey>(BackupNavKey.Start, TestNavKey, SecondTestNavKey)

        reducer.replaceDownTo(
            backStack = backStack,
            from = TestNavKey,
            bottom = TestNavKey,
            destination = ReplacementTestNavKey,
        )

        assertEquals(
            expected = listOf<NavKey>(BackupNavKey.Start, TestNavKey, SecondTestNavKey),
            actual = backStack,
        )
    }

    @Test
    fun replaceDownTo_bottomMissing_keepsBackStack() {
        val backStack = mutableListOf<NavKey>(BackupNavKey.Start, SecondTestNavKey)

        reducer.replaceDownTo(
            backStack = backStack,
            from = SecondTestNavKey,
            bottom = TestNavKey,
            destination = ReplacementTestNavKey,
        )

        assertEquals(
            expected = listOf<NavKey>(BackupNavKey.Start, SecondTestNavKey),
            actual = backStack,
        )
    }
}
