package app.grapheneos.backup.ui.choose.messages.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import app.grapheneos.backup.ui.choose.category.navigation.reconnect
import app.grapheneos.backup.ui.choose.messages.screen.MessagesCallsScreen
import app.grapheneos.backup.ui.choose.messages.screen.MessagesCallsViewModel
import app.grapheneos.backup.ui.navigation.LocalNavigator
import app.grapheneos.backup.ui.navigation.currentWindowLayout
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

internal fun EntryProviderScope<NavKey>.messagesCallsEntries() {
    entry<MessagesCallsNavKey> { key ->
        val navigator = LocalNavigator.current

        MessagesCallsScreen(
            screenModel = koinViewModel<MessagesCallsViewModel>(
                parameters = { parametersOf(key.connectionId) },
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
