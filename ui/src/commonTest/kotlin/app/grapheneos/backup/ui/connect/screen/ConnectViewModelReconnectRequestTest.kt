package app.grapheneos.backup.ui.connect.screen

import app.grapheneos.backup.ui.connect.data.model.PhoneConnectionEvent
import app.grapheneos.backup.ui.testutil.runViewModelTest
import dev.mokkery.matcher.any
import dev.mokkery.verify
import dev.mokkery.verify.VerifyMode
import kotlin.test.Test
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.runCurrent

internal class ConnectViewModelReconnectRequestTest {
    @Test
    fun reconnected_waitingForAnswer_asksNewPhoneForPermission(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val source = createPhoneConnectionSource(events = events)
            createConnectViewModel(dispatcher = dispatcher, source = source)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(reconnectedAsSecondPhone)
            runCurrent()

            verify(VerifyMode.exactly(1)) { source.requestPermission(phoneId = secondPhone.id) }
        }
    }

    @Test
    fun onAllowAgainClick_declinedThenReconnected_asksNewPhoneForPermission(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val source = createPhoneConnectionSource(events = events)
            val viewModel = createConnectViewModel(dispatcher = dispatcher, source = source)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = false))
            events.send(reconnectedAsSecondPhone)
            runCurrent()
            viewModel.onAllowAgainClick()

            verify(VerifyMode.exactly(1)) { source.requestPermission(phoneId = secondPhone.id) }
        }
    }

    @Test
    fun onAllowAgainClick_reconnectedTwice_asksLatestPhoneForPermission(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val source = createPhoneConnectionSource(events = events)
            val viewModel = createConnectViewModel(dispatcher = dispatcher, source = source)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = true))
            events.send(reconnectedAsSecondPhone)
            events.send(reconnectedAsThirdPhone)
            runCurrent()
            viewModel.onAllowAgainClick()

            verify(VerifyMode.exactly(1)) { source.requestPermission(phoneId = thirdPhone.id) }
        }
    }

    @Test
    fun reconnected_otherPhoneWhileWaitingForAnswer_asksNoPhoneAgain(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val source = createPhoneConnectionSource(events = events)
            createConnectViewModel(dispatcher = dispatcher, source = source)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(reconnectedAsThirdPhone)
            runCurrent()

            verify(VerifyMode.exactly(1)) { source.requestPermission(phoneId = any()) }
        }
    }
}
