package org.grapheneos.backup.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import org.grapheneos.backup.ui.core.AppTheme
import org.grapheneos.backup.ui.navigation.BackupNavHost
import org.grapheneos.backup.ui.start.navigation.startEntries

/**
 * The web application, which shows the title screen.
 */
@Composable
public fun BackupApp(
    modifier: Modifier = Modifier,
) {
    AppTheme {
        val entries = remember {
            entryProvider<NavKey> {
                startEntries()
            }
        }

        BackupNavHost(
            entryProvider = entries,
            modifier = modifier,
        )
    }
}
