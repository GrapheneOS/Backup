package app.grapheneos.backup.ui.connect.screen

import app.grapheneos.backup.source.d2d.data.model.PhoneConnectionEvent
import app.grapheneos.backup.ui.testutil.runViewModelTest
import dev.mokkery.matcher.any
import dev.mokkery.verify
import dev.mokkery.verify.VerifyMode
import kotlin.test.Test
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.runCurrent

internal class ConnectViewModelPermissionRequestTest {
    @Test
    fun discovery_onePhone_asksPhoneForPermission(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val source = createPhoneConnectionSource(events = events)
            createConnectViewModel(dispatcher = dispatcher, source = source)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            runCurrent()

            verify(VerifyMode.exactly(1)) { source.requestPermission(phoneId = firstPhone.id) }
        }
    }

    @Test
    fun discovery_severalPhones_asksNoPhoneForPermission(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val source = createPhoneConnectionSource(events = events)
            createConnectViewModel(dispatcher = dispatcher, source = source)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone, secondPhone)))
            runCurrent()

            verify(VerifyMode.not) { source.requestPermission(phoneId = any()) }
        }
    }

    @Test
    fun onContinueClick_choose_asksSelectedPhoneForPermission(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val source = createPhoneConnectionSource(events = events)
            val viewModel = createConnectViewModel(dispatcher = dispatcher, source = source)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone, secondPhone)))
            runCurrent()
            viewModel.onPhoneClick(phone = secondPhone)
            viewModel.onContinueClick()

            verify(VerifyMode.exactly(1)) { source.requestPermission(phoneId = secondPhone.id) }
        }
    }

    @Test
    fun onContinueClick_clickedTwice_asksSelectedPhoneOnce(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val source = createPhoneConnectionSource(events = events)
            val viewModel = createConnectViewModel(dispatcher = dispatcher, source = source)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone, secondPhone)))
            runCurrent()
            viewModel.onContinueClick()
            viewModel.onContinueClick()

            verify(VerifyMode.exactly(1)) { source.requestPermission(phoneId = any()) }
        }
    }

    @Test
    fun onAllowAgainClick_declined_asksPhoneForPermissionAgain(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val source = createPhoneConnectionSource(events = events)
            val viewModel = createConnectViewModel(dispatcher = dispatcher, source = source)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = false))
            runCurrent()
            viewModel.onAllowAgainClick()

            verify(VerifyMode.exactly(2)) { source.requestPermission(phoneId = firstPhone.id) }
        }
    }

    @Test
    fun onCheckCableClick_declinedPhoneOnCable_asksPhoneOnce(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val source = createPhoneConnectionSource(events = events)
            val viewModel = createConnectViewModel(dispatcher = dispatcher, source = source)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = false))
            runCurrent()
            viewModel.onCheckCableClick()

            verify(VerifyMode.exactly(1)) { source.requestPermission(phoneId = firstPhone.id) }
        }
    }

    @Test
    fun onAllowAgainClick_accessAgain_asksNewPhoneForPermission(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val source = createPhoneConnectionSource(events = events)
            val viewModel = createConnectViewModel(dispatcher = dispatcher, source = source)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = true))
            events.send(reconnectedAsSecondPhone)
            runCurrent()
            viewModel.onAllowAgainClick()

            verify(VerifyMode.exactly(1)) { source.requestPermission(phoneId = secondPhone.id) }
        }
    }

    @Test
    fun onAllowAgainClick_promptClosedWithoutAnswer_asksPhoneForPermissionAgain(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val source = createPhoneConnectionSource(events = events)
            val viewModel = createConnectViewModel(dispatcher = dispatcher, source = source)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            runCurrent()
            viewModel.onAllowAgainClick()

            verify(VerifyMode.exactly(2)) { source.requestPermission(phoneId = firstPhone.id) }
        }
    }

    @Test
    fun onAllowAgainClick_declinedThenOtherPhonePlugged_asksOtherPhoneForPermission(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val source = createPhoneConnectionSource(events = events)
            val viewModel = createConnectViewModel(dispatcher = dispatcher, source = source)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = false))
            events.send(PhoneConnectionEvent.Discovery(phones = listOf(secondPhone)))
            runCurrent()
            viewModel.onAllowAgainClick()

            verify(VerifyMode.exactly(1)) { source.requestPermission(phoneId = secondPhone.id) }
        }
    }

    @Test
    fun onCheckCableClick_declinedWithSeveralPhones_asksNoPhoneAgain(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val source = createPhoneConnectionSource(events = events)
            val viewModel = createConnectViewModel(dispatcher = dispatcher, source = source)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone, secondPhone)))
            runCurrent()
            viewModel.onContinueClick()
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = false))
            runCurrent()
            viewModel.onCheckCableClick()

            verify(VerifyMode.exactly(1)) { source.requestPermission(phoneId = any()) }
        }
    }
}
