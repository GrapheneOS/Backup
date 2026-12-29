package app.grapheneos.backup.source.d2d.data

import app.cash.turbine.test
import app.grapheneos.backup.source.d2d.data.model.AttachedUsbDevice
import app.grapheneos.backup.source.d2d.data.model.PhoneConnectionEvent
import app.grapheneos.backup.source.d2d.data.model.PhoneDisconnectedException
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest

internal class PhoneConnectionSourceImplPermissionTest {
    private val devices = MutableStateFlow(emptyList<AttachedUsbDevice>())

    private val usbDeviceSource = mockk<UsbDeviceSource> {
        every { observeDevices() } returns devices
    }

    private val source = PhoneConnectionSourceImpl(usbDeviceSource = usbDeviceSource)

    @Test
    fun requestPermission_userAllowsPhoneInAccessoryMode_sendsGranted() {
        devices.value = listOf(pixelAccessory)
        coEvery { usbDeviceSource.requestAccess(id = pixelAccessory.id) } returns true

        runTest {
            assertEquals(
                expected = PhoneConnectionEvent.PermissionResult(
                    id = phoneIdOf(pixelAccessory),
                    granted = true,
                ),
                actual = permissionResultOf(device = pixelAccessory),
            )
        }
    }

    @Test
    fun requestPermission_userDenies_sendsDenied() {
        devices.value = listOf(pixel)
        coEvery { usbDeviceSource.requestAccess(id = pixel.id) } returns false

        runTest {
            assertEquals(
                expected = PhoneConnectionEvent.PermissionResult(
                    id = phoneIdOf(pixel),
                    granted = false,
                ),
                actual = permissionResultOf(device = pixel),
            )
        }
    }

    @Test
    fun requestPermission_phoneLeavesFirst_sendsNoResult() {
        devices.value = listOf(pixel)
        coEvery { usbDeviceSource.requestAccess(id = pixel.id) } throws PhoneDisconnectedException()

        runTest {
            source.observeEvents().test {
                skipItems(count = 1)

                source.requestPermission(phoneId = phoneIdOf(pixel))

                expectNoEvents()
            }
        }
    }

    @Test
    fun requestPermission_phoneLeftBefore_nextRequestIsAnswered() {
        devices.value = listOf(pixel, galaxy)
        coEvery { usbDeviceSource.requestAccess(id = pixel.id) } throws PhoneDisconnectedException()
        coEvery { usbDeviceSource.requestAccess(id = galaxy.id) } returns false

        runTest {
            source.observeEvents().test {
                skipItems(count = 1)

                source.requestPermission(phoneId = phoneIdOf(pixel))
                testScheduler.runCurrent()
                source.requestPermission(phoneId = phoneIdOf(galaxy))

                assertEquals(
                    expected = PhoneConnectionEvent.PermissionResult(
                        id = phoneIdOf(galaxy),
                        granted = false,
                    ),
                    actual = awaitItem(),
                )
            }
        }
    }

    @Test
    fun requestPermission_olderAnswerComesLater_answersOnlyTheNewRequest() {
        val olderAnswer = CompletableDeferred<Boolean>()
        devices.value = listOf(pixel, galaxy)
        coEvery { usbDeviceSource.requestAccess(id = pixel.id) } coAnswers { olderAnswer.await() }
        coEvery { usbDeviceSource.requestAccess(id = galaxy.id) } returns false

        runTest {
            source.observeEvents().test {
                skipItems(count = 1)

                source.requestPermission(phoneId = phoneIdOf(pixel))
                testScheduler.runCurrent()
                source.requestPermission(phoneId = phoneIdOf(galaxy))
                testScheduler.runCurrent()
                olderAnswer.complete(true)

                assertEquals(
                    expected = PhoneConnectionEvent.PermissionResult(
                        id = phoneIdOf(galaxy),
                        granted = false,
                    ),
                    actual = awaitItem(),
                )
                expectNoEvents()
            }
        }
    }

    @Test
    fun requestPermission_olderScreenStillListens_answersTheNewerOne() {
        devices.value = listOf(pixelAccessory)
        coEvery { usbDeviceSource.requestAccess(id = pixelAccessory.id) } returns true

        runTest {
            source.observeEvents().test {
                skipItems(count = 1)

                assertEquals(
                    expected = PhoneConnectionEvent.PermissionResult(
                        id = phoneIdOf(pixelAccessory),
                        granted = true,
                    ),
                    actual = permissionResultOf(device = pixelAccessory),
                )
                expectNoEvents()
            }
        }
    }

    @Test
    fun requestPermission_searchedAgainBeforeAnswer_stillAnswers() {
        val answer = CompletableDeferred<Boolean>()
        devices.value = listOf(pixel)
        coEvery { usbDeviceSource.requestAccess(id = pixel.id) } coAnswers { answer.await() }

        runTest {
            source.observeEvents().test {
                skipItems(count = 1)

                source.requestPermission(phoneId = phoneIdOf(pixel))
                source.searchAgain()
                skipItems(count = 1)
                answer.complete(false)

                assertEquals(
                    expected = PhoneConnectionEvent.PermissionResult(
                        id = phoneIdOf(pixel),
                        granted = false,
                    ),
                    actual = awaitItem(),
                )
            }
        }
    }

    @Test
    fun requestPermission_beforeAnyoneListens_opensNoPrompt() {
        devices.value = listOf(pixel)
        source.requestPermission(phoneId = phoneIdOf(pixel))

        runTest {
            source.observeEvents().test {
                skipItems(count = 1)
                expectNoEvents()
            }
        }

        coVerify(exactly = 0) { usbDeviceSource.requestAccess(id = any()) }
    }

    private suspend fun permissionResultOf(device: AttachedUsbDevice): PhoneConnectionEvent {
        lateinit var result: PhoneConnectionEvent

        source.observeEvents().test {
            skipItems(count = 1)

            source.requestPermission(phoneId = phoneIdOf(device))

            result = awaitItem()
        }

        return result
    }
}
