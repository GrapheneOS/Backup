package app.grapheneos.backup.ui.connect.navigation

import androidx.navigation3.runtime.NavKey
import app.grapheneos.backup.ui.navigation.ConnectionId
import kotlin.uuid.Uuid
import kotlinx.serialization.Serializable

@Serializable
internal data class ConnectPhoneNavKey(
    val connectionId: ConnectionId,
) : NavKey

// A new id gives each attempt its own screen state, even while the previous one animates out.
internal fun newConnectPhoneNavKey(): ConnectPhoneNavKey {
    return ConnectPhoneNavKey(
        connectionId = ConnectionId(value = Uuid.random().toString()),
    )
}
