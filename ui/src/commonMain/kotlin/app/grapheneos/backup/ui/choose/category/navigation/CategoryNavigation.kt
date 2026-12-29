package app.grapheneos.backup.ui.choose.category.navigation

import androidx.navigation3.runtime.NavKey
import app.grapheneos.backup.ui.choose.navigation.ChooseDataNavKey
import app.grapheneos.backup.ui.connect.navigation.newConnectPhoneNavKey
import app.grapheneos.backup.ui.navigation.ConnectionId
import app.grapheneos.backup.ui.navigation.Navigator

// Choose belongs to the lost connection too, so Connect replaces both it and the category screen.
internal fun Navigator.reconnect(from: NavKey, connectionId: ConnectionId) {
    replaceDownTo(
        from = from,
        bottom = ChooseDataNavKey(connectionId = connectionId),
        destination = newConnectPhoneNavKey(),
    )
}
