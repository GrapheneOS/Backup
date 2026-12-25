package app.grapheneos.backup.ui.choose.settings.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import app.grapheneos.backup.ui.choose.category.navigation.reconnect
import app.grapheneos.backup.ui.choose.settings.screen.SettingsScreen
import app.grapheneos.backup.ui.choose.settings.screen.SettingsViewModel
import app.grapheneos.backup.ui.navigation.LocalNavigator
import app.grapheneos.backup.ui.navigation.currentWindowLayout
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

internal fun EntryProviderScope<NavKey>.settingsEntries() {
    entry<SettingsNavKey> { key ->
        val navigator = LocalNavigator.current

        SettingsScreen(
            screenModel = koinViewModel<SettingsViewModel>(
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
