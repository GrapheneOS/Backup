package org.grapheneos.backup.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import org.grapheneos.backup.ui.core.DeviceTheme
import org.grapheneos.backup.ui.navigation.BackupNavHost
import org.grapheneos.backup.ui.start.navigation.deviceStartEntries

/**
 * The Android application, which opens on the Start screen. [onFinish] closes the app when a
 * screen finishes the flow; system Back on the first destination closes it without [onFinish].
 * Give [onSkipClick] only when the setup wizard opens the app: it adds Skip to the Start screen.
 */
@Composable
public fun DeviceBackupApp(
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
    onSkipClick: (() -> Unit)? = null,
) {
    DeviceTheme {
        val entries = remember(
            key1 = onSkipClick,
        ) {
            entryProvider<NavKey> {
                deviceStartEntries(onSkipClick = onSkipClick)
            }
        }

        BackupNavHost(
            entryProvider = entries,
            modifier = modifier,
            onFinish = onFinish,
        )
    }
}
