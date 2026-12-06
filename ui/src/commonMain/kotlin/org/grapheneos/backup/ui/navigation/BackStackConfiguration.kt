package org.grapheneos.backup.ui.navigation

import androidx.navigation3.runtime.NavKey
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

/**
 * How the back stack is saved and restored. Outside Android nothing finds the serializer of a
 * key by reflection, so every [BackupNavKey] is registered here by hand.
 */
internal val backStackConfiguration: SavedStateConfiguration = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(BackupNavKey.Start::class)
        }
    }
}
