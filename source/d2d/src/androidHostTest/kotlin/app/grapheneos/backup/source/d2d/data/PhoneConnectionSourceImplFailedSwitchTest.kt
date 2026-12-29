package app.grapheneos.backup.source.d2d.data

import app.grapheneos.backup.source.d2d.data.model.AccessoryModeException
import io.mockk.coEvery
import io.mockk.coVerify
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The user allows access to a device that then doesn't come back in accessory mode. */
@RunWith(RobolectricTestRunner::class)
internal class PhoneConnectionSourceImplFailedSwitchTest {
    private val devices = MutableStateFlow(listOf(pixel))

    private val usbDeviceSource = usbDeviceSourceAllowing(devices = devices)

    private val source = PhoneConnectionSourceImpl(usbDeviceSource = usbDeviceSource)

    @Test
    fun switch_phoneRefuses_leavesItOut() {
        devices.value = listOf(pixel, galaxy)
        coEvery { usbDeviceSource.startAccessoryMode(id = pixel.id) } throws
            AccessoryModeException()

        source.runSwitchTest {
            assertEquals(expected = discoveryOf(galaxy), actual = awaitItem())
        }
    }

    @Test
    fun switch_refusingPhonePluggedInAgain_listsItAgain() {
        val pluggedInAgain = pixel.withDepartureCount(count = 1)
        coEvery { usbDeviceSource.startAccessoryMode(id = pixel.id) } throws
            AccessoryModeException()

        source.runSwitchTest {
            skipItems(count = 1)

            devices.value = listOf(pluggedInAgain)

            assertEquals(expected = discoveryOf(pluggedInAgain), actual = awaitItem())
        }
    }

    @Test
    fun switch_refusingPhoneCollectedAnew_listsItAgain() {
        coEvery { usbDeviceSource.startAccessoryMode(id = pixel.id) } throws
            AccessoryModeException()

        source.runSwitchTest {
            assertEquals(expected = discoveryOf(), actual = awaitItem())
        }

        runTest {
            assertEquals(expected = discoveryOf(pixel), actual = source.observeEvents().first())
        }
    }

    @Test
    fun searchAgain_refusingPhoneNextToOther_listsBoth() {
        devices.value = listOf(pixel, galaxy)
        coEvery { usbDeviceSource.startAccessoryMode(id = pixel.id) } throws
            AccessoryModeException()

        source.runSwitchTest {
            skipItems(count = 1)

            source.searchAgain()

            assertEquals(expected = discoveryOf(pixel, galaxy), actual = awaitItem())
        }
    }

    @Test
    fun requestPermission_refusingPhoneSearchedAgain_asksItToSwitchAgain() {
        coEvery { usbDeviceSource.startAccessoryMode(id = pixel.id) } throws
            AccessoryModeException()

        source.runSwitchTest {
            skipItems(count = 1)

            source.searchAgain()
            skipItems(count = 1)
            source.requestPermission(phoneId = phoneIdOf(pixel))
            skipItems(count = 2)
        }

        coVerify(exactly = 2) { usbDeviceSource.startAccessoryMode(id = pixel.id) }
    }

    @Test
    fun switch_phoneLeavesFirst_sendsEmptyDiscovery() {
        coEvery { usbDeviceSource.startAccessoryMode(id = pixel.id) } coAnswers {
            devices.value = emptyList()
            throw AccessoryModeException()
        }

        source.runSwitchTest {
            assertEquals(expected = discoveryOf(), actual = awaitItem())
            expectNoEvents()
        }
    }

    @Test
    fun switch_phoneDoesNotComeBack_sendsEmptyDiscoveryAfterTimeout() {
        source.runSwitchTest { scheduler ->
            devices.value = emptyList()

            assertEquals(expected = discoveryOf(), actual = awaitItem())
            assertEquals(
                expected = SWITCH_TIMEOUT.inWholeMilliseconds,
                actual = scheduler.currentTime,
            )
        }
    }

    @Test
    fun switch_phoneComesBackAfterTimeout_listsIt() {
        source.runSwitchTest {
            devices.value = emptyList()
            skipItems(count = 1)
            devices.value = listOf(pixelAccessory)

            assertEquals(expected = discoveryOf(pixelAccessory), actual = awaitItem())
        }
    }

    @Test
    fun switch_phoneStaysInItsMode_leavesItOut() {
        source.runSwitchTest {
            assertEquals(expected = discoveryOf(), actual = awaitItem())
        }
    }

    @Test
    fun switch_requestedAgainBeforeItFails_triesOnce() {
        source.runSwitchTest {
            source.requestPermission(phoneId = phoneIdOf(pixel))

            assertEquals(expected = discoveryOf(), actual = awaitItem())
            expectNoEvents()
        }

        coVerify(exactly = 1) { usbDeviceSource.startAccessoryMode(id = pixel.id) }
    }
}
