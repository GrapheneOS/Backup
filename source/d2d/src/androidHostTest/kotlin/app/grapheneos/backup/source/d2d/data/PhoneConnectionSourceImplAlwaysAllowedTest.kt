package app.grapheneos.backup.source.d2d.data

import app.grapheneos.backup.source.d2d.data.model.PhoneConnectionEvent
import io.mockk.coEvery
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.MutableStateFlow

/** The user chose "Always allow" for the phone in accessory mode when it was copied before. */
internal class PhoneConnectionSourceImplAlwaysAllowedTest {
    private val devices = MutableStateFlow(listOf(pixel))

    private val usbDeviceSource = usbDeviceSourceAllowing(devices = devices)

    private val source = PhoneConnectionSourceImpl(usbDeviceSource = usbDeviceSource)

    @Test
    fun switch_phoneComesBack_saysThatAppHasAccess() {
        coEvery { usbDeviceSource.hasAccess(id = pixelAccessory.id) } returns true

        source.runSwitchTest {
            devices.value = listOf(pixelAccessory)

            assertEquals(
                expected = PhoneConnectionEvent.Reconnected(
                    previousId = phoneIdOf(pixel),
                    phone = sourcePhoneOf(pixelAccessory),
                    hasAccess = true,
                ),
                actual = awaitItem(),
            )
        }
    }
}
