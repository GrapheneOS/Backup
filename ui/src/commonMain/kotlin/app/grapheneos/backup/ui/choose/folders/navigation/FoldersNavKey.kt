package app.grapheneos.backup.ui.choose.folders.navigation

import androidx.navigation3.runtime.NavKey
import app.grapheneos.backup.ui.choose.data.model.FolderCategory
import app.grapheneos.backup.ui.navigation.ConnectionId
import kotlinx.serialization.Serializable

@Serializable
internal data class FoldersNavKey(
    val connectionId: ConnectionId,
    val category: FolderCategory,
) : NavKey
