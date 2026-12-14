package app.grapheneos.backup.ui.connect.screen

import app.grapheneos.backup.source.d2d.data.model.PhoneConnectionEvent
import app.grapheneos.backup.ui.connect.screen.model.ConnectUiState
import app.grapheneos.backup.ui.testutil.runViewModelTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.runCurrent

internal class ConnectViewModelUnplugTest {
    @Test
    fun discovery_requestedPhoneUnplugged_restartsSearch(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(PhoneConnectionEvent.Discovery(phones = emptyList()))
            runCurrent()

            assertEquals(expected = ConnectUiState.Searching, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun discovery_requestedPhoneStillOnCable_keepsRequest(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone, secondPhone)))
            runCurrent()
            viewModel.onContinueClick()
            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone, thirdPhone)))
            runCurrent()

            assertEquals(expected = firstPhoneConfirmRequest, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun discovery_confirmingPhoneUnplugged_restartsSearch(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = true))
            events.send(PhoneConnectionEvent.Discovery(phones = emptyList()))
            runCurrent()

            assertEquals(expected = ConnectUiState.Searching, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun discovery_confirmingPhoneStillOnCable_keepsConfirm(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = true))
            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone, secondPhone)))
            runCurrent()

            assertEquals(
                expected = ConnectUiState.Confirm(phone = firstPhone),
                actual = viewModel.uiState.value,
            )
        }
    }

    @Test
    fun discovery_readingPhoneStillOnCable_keepsReading(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = true))
            events.send(PhoneConnectionEvent.PhoneAccepted(id = firstPhone.id))
            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone, secondPhone)))
            runCurrent()

            assertEquals(
                expected = ConnectUiState.Reading(phone = firstPhone),
                actual = viewModel.uiState.value,
            )
        }
    }

    @Test
    fun discovery_readingPhoneUnplugged_restartsSearch(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = true))
            events.send(PhoneConnectionEvent.PhoneAccepted(id = firstPhone.id))
            events.send(PhoneConnectionEvent.Discovery(phones = emptyList()))
            runCurrent()

            assertEquals(expected = ConnectUiState.Searching, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun discovery_readingPhoneUnpluggedWithOtherOnCable_requestsOtherPhone(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = true))
            events.send(PhoneConnectionEvent.PhoneAccepted(id = firstPhone.id))
            events.send(PhoneConnectionEvent.Discovery(phones = listOf(secondPhone)))
            runCurrent()

            assertEquals(expected = secondPhoneConfirmRequest, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun discovery_confirmingPhoneUnpluggedWithOthersOnCable_showsChoice(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = true))
            events.send(PhoneConnectionEvent.Discovery(phones = listOf(secondPhone, thirdPhone)))
            runCurrent()

            assertEquals(
                expected = ConnectUiState.Choose(
                    phones = persistentListOf(secondPhone, thirdPhone),
                    selected = secondPhone,
                ),
                actual = viewModel.uiState.value,
            )
        }
    }

    @Test
    fun discovery_accessAgainPhoneUnplugged_keepsAccessAgain(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = true))
            events.send(reconnectedAsSecondPhone)
            events.send(PhoneConnectionEvent.Discovery(phones = emptyList()))
            runCurrent()

            assertEquals(
                expected = ConnectUiState.AccessAgain(request = secondPhoneConfirmRequest),
                actual = viewModel.uiState.value,
            )
        }
    }
}
