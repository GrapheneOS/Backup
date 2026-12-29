package app.grapheneos.backup.source.d2d.data

import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import app.grapheneos.backup.source.d2d.data.model.AttachedUsbDevice
import app.grapheneos.backup.source.d2d.data.model.PhoneConnectionEvent
import io.mockk.coEvery
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.runTest

/** How long a phone may take to come back after it was told to switch. */
internal val SWITCH_TIMEOUT = 10.seconds

/**
 * The user allows access to each device, only for this time, and each agrees to switch to accessory
 * mode.
 */
internal fun usbDeviceSourceAllowing(devices: Flow<List<AttachedUsbDevice>>): UsbDeviceSource {
    return mockk {
        every { observeDevices() } returns devices
        coEvery { requestAccess(id = any()) } returns true
        coEvery { hasAccess(id = any()) } returns false
        coEvery { startAccessoryMode(id = any()) } just runs
    }
}

/** Runs [block] once [pixel] was told to switch to accessory mode, after the event about that. */
internal fun PhoneConnectionSource.runSwitchTest(
    block: suspend ReceiveTurbine<PhoneConnectionEvent>.(TestCoroutineScheduler) -> Unit,
) {
    runTest {
        observeEvents().test {
            skipItems(count = 1)

            requestPermission(phoneId = phoneIdOf(pixel))
            assertEquals(
                expected = PhoneConnectionEvent.SwitchStarted(id = phoneIdOf(pixel)),
                actual = awaitItem(),
            )

            block(testScheduler)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
