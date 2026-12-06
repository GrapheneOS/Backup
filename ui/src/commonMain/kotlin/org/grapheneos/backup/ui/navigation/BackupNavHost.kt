package org.grapheneos.backup.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay

/**
 * Shows the back stack that starts at [BackupNavKey.Start], one destination at a time.
 * [onFinish] runs when a screen calls [Navigator.finish], or [Navigator.back] on the first
 * destination. System Back on the first destination is left to the platform.
 */
@Composable
internal fun BackupNavHost(
    entryProvider: (NavKey) -> NavEntry<NavKey>,
    modifier: Modifier = Modifier,
    navigationReducer: NavigationReducer = defaultNavigationReducer,
    onFinish: () -> Unit = {},
) {
    val backStack = rememberNavBackStack(
        configuration = backStackConfiguration,
        elements = arrayOf(BackupNavKey.Start),
    )
    val navigator = rememberNavigator(
        backStack = backStack,
        navigationReducer = navigationReducer,
        onFinish = onFinish,
    )

    CompositionLocalProvider(
        value = LocalNavigator provides navigator,
    ) {
        NavDisplay(
            backStack = backStack,
            modifier = modifier,
            onBack = navigator::back,
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
            entryProvider = entryProvider,
        )
    }
}

private val defaultNavigationReducer: NavigationReducer = NavigationReducerImpl()
