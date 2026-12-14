package app.grapheneos.backup.source.d2d.data

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest

internal class PhoneConnectionSourceImplTest {
    @Test
    fun observeEvents_withoutUsbLink_sendsNothing() {
        runTest {
            val events = PhoneConnectionSourceImpl().observeEvents().toList()

            assertEquals(expected = emptyList(), actual = events)
        }
    }
}
