package app.grapheneos.backup.source.d2d.data

import android.hardware.usb.UsbConstants
import app.cash.turbine.test
import app.grapheneos.backup.source.d2d.data.model.AttachedUsbDevice
import io.mockk.every
import io.mockk.mockk
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest

internal class PhoneConnectionSourceImplFilterTest {
    private val devices = MutableStateFlow(emptyList<AttachedUsbDevice>())

    private val usbDeviceSource = mockk<UsbDeviceSource> {
        every { observeDevices() } returns devices
    }

    private val source = PhoneConnectionSourceImpl(usbDeviceSource = usbDeviceSource)

    @Test
    fun observeEvents_iPhone_isLeftOut() {
        devices.value = listOf(pixel.copy(vendorId = 0x05AC))

        runTest {
            source.observeEvents().test {
                expectNoEvents()
            }
        }
    }

    @Test
    fun observeEvents_phoneUsedAsWebcam_isLeftOut() {
        devices.value = listOf(
            pixel.copy(
                interfaceClasses = pixel.interfaceClasses + UsbConstants.USB_CLASS_VIDEO,
            ),
        )

        runTest {
            source.observeEvents().test {
                expectNoEvents()
            }
        }
    }

    @Test
    fun observeEvents_headset_isLeftOut() {
        devices.value = listOf(headset)

        runTest {
            source.observeEvents().test {
                expectNoEvents()
            }
        }
    }

    @Test
    fun observeEvents_phoneUsedAsMidiDevice_isListed() {
        devices.value = listOf(midiPhone)

        runTest {
            source.observeEvents().test {
                assertEquals(expected = discoveryOf(midiPhone), actual = awaitItem())
            }
        }
    }

    @Test
    fun observeEvents_devicesThatAreNoPhones_areLeftOut() {
        val interfaceClasses = listOf(
            UsbConstants.USB_CLASS_PRINTER,
            UsbConstants.USB_CLASS_MASS_STORAGE,
            UsbConstants.USB_CLASS_CSCID,
            UsbConstants.USB_CLASS_WIRELESS_CONTROLLER,
            0x11,
        )
        devices.value = interfaceClasses.map { interfaceClass ->
            keyboard.copy(interfaceClasses = setOf(interfaceClass))
        }

        runTest {
            source.observeEvents().test {
                expectNoEvents()
            }
        }
    }

    @Test
    fun observeEvents_phoneWithKeyboardInterfaceToo_isListed() {
        val phone = pixel.copy(
            interfaceClasses = pixel.interfaceClasses + keyboard.interfaceClasses,
        )
        devices.value = listOf(phone)

        runTest {
            source.observeEvents().test {
                assertEquals(expected = discoveryOf(phone), actual = awaitItem())
            }
        }
    }

    @Test
    fun observeEvents_deviceWithoutInterfaces_isListed() {
        val device = pixel.copy(interfaceClasses = emptySet())
        devices.value = listOf(device)

        runTest {
            source.observeEvents().test {
                assertEquals(expected = discoveryOf(device), actual = awaitItem())
            }
        }
    }
}
