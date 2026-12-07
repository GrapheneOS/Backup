package app.grapheneos.backup.ui.start.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import app.grapheneos.backup.ui.navigation.BackupNavKey
import app.grapheneos.backup.ui.start.screen.WebStartScreen

internal fun EntryProviderScope<NavKey>.webStartEntries() {
    entry<BackupNavKey.Start> {
        WebStartScreen()
    }
}
