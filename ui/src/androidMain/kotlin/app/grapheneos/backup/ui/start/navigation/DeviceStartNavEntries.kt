package app.grapheneos.backup.ui.start.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import app.grapheneos.backup.ui.navigation.BackupNavKey
import app.grapheneos.backup.ui.navigation.currentWindowLayout
import app.grapheneos.backup.ui.start.screen.DeviceStartScreen

internal fun EntryProviderScope<NavKey>.deviceStartEntries() {
    entry<BackupNavKey.Start> {
        // The options open Connect and Restore, which the app doesn't have yet.
        DeviceStartScreen(
            layout = currentWindowLayout(),
            onPhoneClick = {},
            onComputerClick = {},
        )
    }
}
