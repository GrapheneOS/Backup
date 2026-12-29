package app.grapheneos.backup.ui.choose.navigation

import androidx.navigation3.runtime.NavKey
import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.ui.choose.data.model.FolderCategory
import app.grapheneos.backup.ui.choose.folders.navigation.FoldersNavKey
import app.grapheneos.backup.ui.choose.messages.navigation.MessagesCallsNavKey
import app.grapheneos.backup.ui.choose.settings.navigation.SettingsNavKey
import app.grapheneos.backup.ui.navigation.ConnectionId

internal fun DataCategory.navKey(connectionId: ConnectionId): NavKey? {
    return when (this) {
        DataCategory.MESSAGES_CALLS -> MessagesCallsNavKey(connectionId = connectionId)
        DataCategory.SETTINGS -> SettingsNavKey(connectionId = connectionId)

        DataCategory.PHOTOS -> {
            FoldersNavKey(
                connectionId = connectionId,
                category = FolderCategory.PHOTOS,
            )
        }

        DataCategory.FILES -> {
            FoldersNavKey(
                connectionId = connectionId,
                category = FolderCategory.FILES,
            )
        }

        // These categories have no screens yet.
        DataCategory.CONTACTS,
        DataCategory.APPS,
        -> null
    }
}
