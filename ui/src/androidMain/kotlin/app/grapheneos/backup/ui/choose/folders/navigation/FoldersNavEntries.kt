package app.grapheneos.backup.ui.choose.folders.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import app.grapheneos.backup.ui.choose.category.navigation.reconnect
import app.grapheneos.backup.ui.choose.folders.screen.FoldersScreen
import app.grapheneos.backup.ui.choose.folders.screen.FoldersViewModel
import app.grapheneos.backup.ui.navigation.LocalNavigator
import app.grapheneos.backup.ui.navigation.currentWindowLayout
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

internal fun EntryProviderScope<NavKey>.foldersEntries() {
    entry<FoldersNavKey> { key ->
        val navigator = LocalNavigator.current

        FoldersScreen(
            category = key.category,
            screenModel = koinViewModel<FoldersViewModel>(
                parameters = { parametersOf(key.connectionId, key.category) },
            ),
            layout = currentWindowLayout(),
            onBackClick = {
                navigator.close(from = key)
            },
            onPhoneDisconnect = {
                navigator.reconnect(
                    from = key,
                    connectionId = key.connectionId,
                )
            },
            // Choose shows the failure and offers to read the other phone again.
            onInventoryFail = {
                navigator.close(from = key)
            },
        )
    }
}
