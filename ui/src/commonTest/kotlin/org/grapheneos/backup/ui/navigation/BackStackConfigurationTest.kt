package org.grapheneos.backup.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlinx.serialization.descriptors.elementNames
import kotlinx.serialization.serializer

internal class BackStackConfigurationTest {
    @Test
    fun backupNavKeySerializer_always_listsStartKey() {
        assertContains(
            iterable = navKeySerialNames(),
            element = serializer<BackupNavKey.Start>().descriptor.serialName,
        )
    }

    @Test
    fun backStackConfiguration_forEveryNavKey_hasPolymorphicSerializer() {
        val serializersModule = backStackConfiguration.serializersModule

        val unregisteredSerialNames = navKeySerialNames().filter { serialName ->
            val serializer = serializersModule.getPolymorphic(
                baseClass = NavKey::class,
                serializedClassName = serialName,
            )

            serializer == null
        }

        assertEquals(
            expected = emptyList(),
            actual = unregisteredSerialNames,
        )
    }

    /**
     * The serial names of all [BackupNavKey] subclasses, as the compiler plugin lists them in
     * the descriptor of the sealed interface. Needs no reflection, so it works on every target.
     */
    private fun navKeySerialNames(): List<String> {
        val sealedDescriptor = serializer<BackupNavKey>().descriptor
        val subclassesIndex = sealedDescriptor.getElementIndex(name = SEALED_SUBCLASSES_ELEMENT)

        return sealedDescriptor
            .getElementDescriptor(index = subclassesIndex)
            .elementNames
            .toList()
    }

    private companion object {
        // kotlinx.serialization, SealedClassSerializer: the element that holds one child
        // descriptor per subclass.
        private const val SEALED_SUBCLASSES_ELEMENT = "value"
    }
}
