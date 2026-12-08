package app.grapheneos.backup.ui.navigation

import androidx.navigation3.runtime.NavKey
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

/**
 * How the back stack is saved and restored. Outside Android nothing finds the serializer of a
 * key by reflection, so the serializers of all [BackupNavKey] subclasses are registered here.
 */
internal val backStackConfiguration: SavedStateConfiguration = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclassesOfSealed<BackupNavKey>()
        }
    }
}
