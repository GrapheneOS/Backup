package app.grapheneos.backup.ui.choose.navigation

import androidx.navigation3.runtime.NavKey
import app.grapheneos.backup.ui.connect.navigation.ConnectionId
import kotlinx.serialization.Serializable

@Serializable
internal data class ChooseDataNavKey(
    val connectionId: ConnectionId,
) : NavKey
