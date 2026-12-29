package app.grapheneos.backup.ui.choose.settings.navigation

import androidx.navigation3.runtime.NavKey
import app.grapheneos.backup.ui.navigation.ConnectionId
import kotlinx.serialization.Serializable

@Serializable
internal data class SettingsNavKey(
    val connectionId: ConnectionId,
) : NavKey
