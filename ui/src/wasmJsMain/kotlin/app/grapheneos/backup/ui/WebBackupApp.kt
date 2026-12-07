package app.grapheneos.backup.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import app.grapheneos.backup.ui.core.AppTheme
import app.grapheneos.backup.ui.navigation.BackupNavHost
import app.grapheneos.backup.ui.start.navigation.webStartEntries

/**
 * The web application, which shows the title screen.
 */
@Composable
public fun WebBackupApp(
    modifier: Modifier = Modifier,
) {
    AppTheme {
        val entries = remember {
            entryProvider<NavKey> {
                webStartEntries()
            }
        }

        BackupNavHost(
            entryProvider = entries,
            modifier = modifier,
        )
    }
}
