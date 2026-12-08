package app.grapheneos.backup.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * The destinations of the app. The back stack is saved state: a key carries ids and choices
 * only, never a secret or user data. [backStackConfiguration] registers every subclass.
 */
@Serializable
internal sealed interface BackupNavKey : NavKey {
    @Serializable
    data object Start : BackupNavKey
}
