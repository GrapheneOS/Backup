package app.grapheneos.backup.ui.start.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import app.grapheneos.backup.ui.connect.navigation.newConnectPhoneNavKey
import app.grapheneos.backup.ui.navigation.BackupNavKey
import app.grapheneos.backup.ui.navigation.LocalNavigator
import app.grapheneos.backup.ui.navigation.currentWindowLayout
import app.grapheneos.backup.ui.start.screen.DeviceStartScreen

internal fun EntryProviderScope<NavKey>.deviceStartEntries() {
    entry<BackupNavKey.Start> { key ->
        val navigator = LocalNavigator.current

        // The computer option opens Restore, which the app doesn't have yet.
        DeviceStartScreen(
            layout = currentWindowLayout(),
            onPhoneClick = {
                // Only the top screen navigates, so a quick second tap doesn't push Connect twice.
                if (navigator.backStack.lastOrNull() == key) {
                    navigator.push(destination = newConnectPhoneNavKey())
                }
            },
            onComputerClick = {},
        )
    }
}
