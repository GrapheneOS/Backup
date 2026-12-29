package app.grapheneos.backup.source.d2d.data

import app.cash.turbine.test
import app.grapheneos.backup.source.d2d.data.model.AttachedUsbDevice
import app.grapheneos.backup.source.d2d.data.model.PhoneConnectionEvent
import io.mockk.every
import io.mockk.mockk
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest

internal class PhoneConnectionSourceImplDiscoveryTest {
    private val devices = MutableStateFlow(emptyList<AttachedUsbDevice>())

    private val usbDeviceSource = mockk<UsbDeviceSource> {
        every { observeDevices() } returns devices
    }

    private val source = PhoneConnectionSourceImpl(usbDeviceSource = usbDeviceSource)

    @Test
    fun observeEvents_phonesOnCable_startsWithThem() {
        devices.value = listOf(pixel, galaxy)

        runTest {
            source.observeEvents().test {
                assertEquals(expected = discoveryOf(pixel, galaxy), actual = awaitItem())
            }
        }
    }

    @Test
    fun observeEvents_nothingOnCable_sendsNothing() {
        runTest {
            source.observeEvents().test {
                expectNoEvents()
            }
        }
    }

    @Test
    fun observeEvents_lastPhoneLeaves_sendsEmptyDiscovery() {
        devices.value = listOf(pixel)

        runTest {
            source.observeEvents().test {
                skipItems(count = 1)

                devices.value = emptyList()

                assertEquals(expected = discoveryOf(), actual = awaitItem())
            }
        }
    }

    @Test
    fun observeEvents_keyboardAdded_sendsNoNewDiscovery() {
        devices.value = listOf(pixel)

        runTest {
            source.observeEvents().test {
                skipItems(count = 1)

                devices.value = listOf(pixel, keyboard)

                expectNoEvents()
            }
        }
    }

    @Test
    fun searchAgain_phonesUnchanged_sendsThemAgain() {
        devices.value = listOf(pixel, keyboard)

        runTest {
            source.observeEvents().test {
                skipItems(count = 1)

                source.searchAgain()

                assertEquals(expected = discoveryOf(pixel), actual = awaitItem())
            }
        }
    }

    @Test
    fun searchAgain_nothingOnCable_sendsEmptyDiscovery() {
        runTest {
            source.observeEvents().test {
                source.searchAgain()

                assertEquals(expected = discoveryOf(), actual = awaitItem())
            }
        }
    }

    @Test
    fun observeEvents_phoneWithBlankProductName_isNamedAfterManufacturer() {
        assertEquals(
            expected = "Google",
            actual = nameOf(device = pixel.copy(productName = " ")),
        )
    }

    @Test
    fun observeEvents_phoneWithoutNames_isUnnamed() {
        assertNull(
            actual = nameOf(device = galaxy.copy(manufacturerName = null, productName = null)),
        )
    }

    @Test
    fun observeEvents_nameWithLineBreaksAndReversedText_leavesHiddenCharactersOut() {
        assertEquals(
            expected = "Pixel 6",
            actual = nameOf(device = pixel.copy(productName = "Pi\nx\u2028e\u2029l\u202E 6")),
        )
    }

    private fun nameOf(device: AttachedUsbDevice): String? {
        devices.value = listOf(device)
        var name: String? = null

        runTest {
            source.observeEvents().test {
                name = (awaitItem() as PhoneConnectionEvent.Discovery).phones.single().name
            }
        }

        return name
    }
}
