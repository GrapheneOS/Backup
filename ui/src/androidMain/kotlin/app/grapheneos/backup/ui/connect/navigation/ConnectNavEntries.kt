package app.grapheneos.backup.ui.connect.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import app.grapheneos.backup.ui.connect.screen.ConnectScreen
import app.grapheneos.backup.ui.connect.screen.ConnectViewModel
import app.grapheneos.backup.ui.navigation.LocalNavigator
import app.grapheneos.backup.ui.navigation.currentWindowIsShort
import app.grapheneos.backup.ui.navigation.currentWindowLayout
import org.koin.compose.viewmodel.koinViewModel

internal fun EntryProviderScope<NavKey>.connectEntries() {
    entry<ConnectPhoneNavKey> {
        val navigator = LocalNavigator.current

        // The inventory screen that comes next doesn't exist yet.
        ConnectScreen(
            screenModel = koinViewModel<ConnectViewModel>(),
            layout = currentWindowLayout(),
            short = currentWindowIsShort(),
            onCloseClick = navigator::back,
            onInventoryReady = {},
        )
    }
}
