package app.grapheneos.backup.ui.connect.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import app.grapheneos.backup.ui.choose.navigation.ChooseDataNavKey
import app.grapheneos.backup.ui.connect.screen.ConnectScreen
import app.grapheneos.backup.ui.connect.screen.ConnectViewModel
import app.grapheneos.backup.ui.navigation.LocalNavigator
import app.grapheneos.backup.ui.navigation.currentWindowLayout
import org.koin.compose.viewmodel.koinViewModel

internal fun EntryProviderScope<NavKey>.connectEntries() {
    entry<ConnectPhoneNavKey> { key ->
        val navigator = LocalNavigator.current

        ConnectScreen(
            screenModel = koinViewModel<ConnectViewModel>(),
            layout = currentWindowLayout(),
            onCloseClick = navigator::back,
            onInventoryReady = {
                // Only the top screen navigates: the effect can arrive just after Back.
                if (navigator.backStack.lastOrNull() == key) {
                    navigator.replaceTop(
                        destination = ChooseDataNavKey(connectionId = key.connectionId),
                    )
                }
            },
        )
    }
}
