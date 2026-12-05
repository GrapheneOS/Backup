package org.grapheneos.backup.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import org.grapheneos.backup.ui.core.DeviceTheme
import org.grapheneos.backup.ui.navigation.BackupNavHost
import org.grapheneos.backup.ui.start.navigation.startEntries

/**
 * The Android application, which shows the title screen. [onFinish] closes the app when a screen
 * finishes the flow; system Back on the first destination closes it without [onFinish].
 */
@Composable
public fun DeviceBackupApp(
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DeviceTheme {
        val entries = remember {
            entryProvider<NavKey> {
                startEntries()
            }
        }

        BackupNavHost(
            entryProvider = entries,
            modifier = modifier,
            onFinish = onFinish,
        )
    }
}
