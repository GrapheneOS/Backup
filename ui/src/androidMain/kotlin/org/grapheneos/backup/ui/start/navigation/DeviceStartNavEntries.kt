package org.grapheneos.backup.ui.start.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import org.grapheneos.backup.ui.navigation.BackupNavKey
import org.grapheneos.backup.ui.start.screen.DeviceStartScreen

internal fun EntryProviderScope<NavKey>.deviceStartEntries(onSkipClick: (() -> Unit)?) {
    entry<BackupNavKey.Start> {
        // The options open Connect and Restore, which the app doesn't have yet.
        DeviceStartScreen(
            onOldPhoneClick = {},
            onComputerClick = {},
            onSkipClick = onSkipClick,
        )
    }
}
