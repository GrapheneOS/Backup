package app.grapheneos.backup.source.d2d.data

import app.grapheneos.backup.source.d2d.data.model.AttachedUsbDevice
import app.grapheneos.backup.source.d2d.data.model.PhoneConnectionEvent
import app.grapheneos.backup.source.d2d.data.model.UsbDeviceId
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

/** The user allows access to a phone that isn't in accessory mode yet, and it switches. */
internal class PhoneConnectionSourceImplSwitchTest {
    private val devices = MutableStateFlow(listOf(pixel))

    private val usbDeviceSource = usbDeviceSourceAllowing(devices = devices)

    private val source = PhoneConnectionSourceImpl(usbDeviceSource = usbDeviceSource)

    @Test
    fun switch_phoneComesBack_sendsReconnected() {
        source.runSwitchTest { scheduler ->
            devices.value = emptyList()
            scheduler.runCurrent()
            devices.value = listOf(pixelAccessory)

            assertEquals(expected = reconnectedAs(device = pixelAccessory), actual = awaitItem())
        }
    }

    @Test
    fun switch_phoneWithUsbDebuggingComesBack_sendsReconnected() {
        val debuggedAccessory = pixelAccessory.copy(productId = 0x2D01)

        source.runSwitchTest {
            devices.value = listOf(debuggedAccessory)

            assertEquals(expected = reconnectedAs(device = debuggedAccessory), actual = awaitItem())
        }
    }

    @Test
    fun switch_phoneComesBackAtSamePath_sendsReconnected() {
        val accessoryAtSamePath = pixelAccessory.copy(id = pixel.withDepartureCount(count = 1).id)

        source.runSwitchTest {
            devices.value = listOf(accessoryAtSamePath)

            assertEquals(
                expected = reconnectedAs(device = accessoryAtSamePath),
                actual = awaitItem(),
            )
        }
    }

    // The app reads the list on another thread, so it can arrive just before the wait is cancelled.
    @Test
    fun switch_phoneComesBackAsTimeRunsOut_sendsReconnected() {
        val events = mutableListOf<PhoneConnectionEvent>()

        runTest {
            every { usbDeviceSource.observeDevices() } returns flow { emitAll(devices) }
                .flowOn(UnconfinedTestDispatcher(scheduler = testScheduler))
            backgroundScope.launch { source.observeEvents().toList(destination = events) }

            // Scheduled before the wait starts, so at the moment when it ends this runs first.
            launch {
                delay(SWITCH_TIMEOUT)
                devices.value = listOf(pixelAccessory)
            }
            runCurrent()
            source.requestPermission(phoneId = phoneIdOf(pixel))
            runCurrent()

            devices.value = emptyList()
            advanceTimeBy(SWITCH_TIMEOUT)
            runCurrent()
        }

        assertContains(iterable = events, element = reconnectedAs(device = pixelAccessory))
    }

    @Test
    fun switch_phoneStillAnswering_sendsOnlySwitchStarted() {
        coEvery { usbDeviceSource.startAccessoryMode(id = pixel.id) } coAnswers {
            awaitCancellation()
        }

        source.runSwitchTest {
            expectNoEvents()
        }
    }

    @Test
    fun switch_phoneAway_sendsNoDiscoveryWithoutIt() {
        source.runSwitchTest { scheduler ->
            devices.value = emptyList()
            scheduler.runCurrent()

            expectNoEvents()
        }
    }

    @Test
    fun switch_otherPhonePluggedInMeanwhile_listsItAfterReconnected() {
        source.runSwitchTest { scheduler ->
            devices.value = listOf(galaxy)
            scheduler.runCurrent()
            devices.value = listOf(galaxy, pixelAccessory)

            assertEquals(expected = reconnectedAs(device = pixelAccessory), actual = awaitItem())
            assertEquals(expected = discoveryOf(galaxy, pixelAccessory), actual = awaitItem())
        }
    }

    @Test
    fun switch_otherPhoneAlreadyInAccessoryMode_isNotTakenForThisOne() {
        val otherAccessory = pixelAccessory.copy(
            id = UsbDeviceId(path = "/dev/bus/usb/001/007", departureCount = 0),
        )
        devices.value = listOf(pixel, otherAccessory)

        source.runSwitchTest { scheduler ->
            devices.value = listOf(otherAccessory)
            scheduler.runCurrent()
            devices.value = listOf(otherAccessory, pixelAccessory)

            assertEquals(expected = reconnectedAs(device = pixelAccessory), actual = awaitItem())
        }
    }

    @Test
    fun switch_otherVendorUsesSameProductId_isNotTakenForThisPhone() {
        val otherDevice = galaxy.copy(productId = pixelAccessory.productId)

        source.runSwitchTest { scheduler ->
            devices.value = listOf(otherDevice)
            scheduler.runCurrent()
            devices.value = listOf(otherDevice, pixelAccessory)

            assertEquals(expected = reconnectedAs(device = pixelAccessory), actual = awaitItem())
        }
    }

    @Test
    fun switch_requestedAgainBeforePhoneLeaves_switchesOnce() {
        source.runSwitchTest { scheduler ->
            source.requestPermission(phoneId = phoneIdOf(pixel))
            scheduler.runCurrent()
            devices.value = listOf(pixelAccessory)
            skipItems(count = 2)

            expectNoEvents()
        }

        coVerify(exactly = 1) { usbDeviceSource.startAccessoryMode(id = pixel.id) }
    }

    private fun reconnectedAs(device: AttachedUsbDevice): PhoneConnectionEvent {
        return PhoneConnectionEvent.Reconnected(
            previousId = phoneIdOf(pixel),
            phone = sourcePhoneOf(device),
            hasAccess = false,
        )
    }
}
