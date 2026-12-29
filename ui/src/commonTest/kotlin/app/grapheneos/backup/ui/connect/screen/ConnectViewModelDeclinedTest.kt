package app.grapheneos.backup.ui.connect.screen

import app.grapheneos.backup.source.d2d.data.model.PhoneConnectionEvent
import app.grapheneos.backup.ui.connect.screen.model.ConnectUiState
import app.grapheneos.backup.ui.testutil.runViewModelTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent

internal class ConnectViewModelDeclinedTest {
    @Test
    fun onAllowAgainClick_declined_requestsPermissionAgain(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = false))
            runCurrent()
            viewModel.onAllowAgainClick()

            assertEquals(expected = firstPhoneConfirmRequest, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun onAllowAgainClick_declinedPhoneUnplugged_restartsSearch(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = false))
            events.send(PhoneConnectionEvent.Discovery(phones = emptyList()))
            runCurrent()
            viewModel.onAllowAgainClick()

            assertEquals(expected = ConnectUiState.Searching, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun onCheckCableClick_declinedPhoneUnplugged_restartsSearch(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = false))
            events.send(PhoneConnectionEvent.Discovery(phones = emptyList()))
            runCurrent()
            viewModel.onCheckCableClick()

            assertEquals(expected = ConnectUiState.Searching, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun onCheckCableClick_otherPhonePlugged_requestsPermissionForPhoneOnCable(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = false))
            events.send(PhoneConnectionEvent.Discovery(phones = emptyList()))
            events.send(PhoneConnectionEvent.Discovery(phones = listOf(secondPhone)))
            runCurrent()
            viewModel.onCheckCableClick()

            assertEquals(expected = secondPhoneConfirmRequest, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun onCheckCableClick_declinedWithSeveralPhones_showsChoiceOfDeclinedPhone(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone, secondPhone)))
            runCurrent()
            viewModel.onPhoneClick(phone = secondPhone)
            viewModel.onContinueClick()
            events.send(PhoneConnectionEvent.PermissionResult(id = secondPhone.id, granted = false))
            runCurrent()
            viewModel.onCheckCableClick()

            assertEquals(
                expected = ConnectUiState.Choose(
                    phones = persistentListOf(firstPhone, secondPhone),
                    selected = secondPhone,
                ),
                actual = viewModel.uiState.value,
            )
        }
    }

    @Test
    fun onCheckCableClick_readingDeclinedWithSeveralPhones_waitsForDiscovery(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone, thirdPhone)))
            runCurrent()
            viewModel.onContinueClick()
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = true))
            events.send(PhoneConnectionEvent.PhoneAccepted(id = firstPhone.id))
            events.send(reconnectedAsSecondPhone)
            runCurrent()
            viewModel.onAllowAgainClick()
            events.send(PhoneConnectionEvent.PermissionResult(id = secondPhone.id, granted = false))
            runCurrent()
            viewModel.onCheckCableClick()

            assertEquals(expected = ConnectUiState.Searching, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun onCheckCableClick_declinedPhoneOnCable_waitsForDiscovery(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = false))
            runCurrent()
            viewModel.onCheckCableClick()

            assertEquals(expected = ConnectUiState.Searching, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun onCheckCableClick_declinedPhonePluggedAgain_requestsPermission(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = false))
            runCurrent()
            viewModel.onCheckCableClick()
            events.send(PhoneConnectionEvent.Discovery(phones = emptyList()))
            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            runCurrent()

            assertEquals(expected = firstPhoneConfirmRequest, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun onCheckCableClick_declinedPhoneNeverPluggedAgain_showsNotFound(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = false))
            runCurrent()
            viewModel.onCheckCableClick()
            advanceTimeBy(SEARCH_TIMEOUT)
            runCurrent()

            assertEquals(expected = ConnectUiState.NotFound, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun discovery_declinedPhoneUnpluggedAfterCheckCable_keepsSearching(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = false))
            runCurrent()
            viewModel.onCheckCableClick()
            events.send(PhoneConnectionEvent.Discovery(phones = emptyList()))
            runCurrent()

            assertEquals(expected = ConnectUiState.Searching, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun onSearchAgainClick_checkCableTimedOut_requestsPermissionForPhoneOnCable(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val source = createPhoneConnectionSource(events = events)
            val viewModel = createConnectViewModel(dispatcher = dispatcher, source = source)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = false))
            runCurrent()
            viewModel.onCheckCableClick()
            advanceTimeBy(SEARCH_TIMEOUT)
            runCurrent()
            source.answerSearchAgain(events = events, phones = listOf(firstPhone))
            viewModel.onSearchAgainClick()
            runCurrent()

            assertEquals(expected = firstPhoneConfirmRequest, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun discovery_declinedPhoneUnplugged_keepsDeclined(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = false))
            events.send(PhoneConnectionEvent.Discovery(phones = emptyList()))
            runCurrent()

            assertEquals(
                expected = ConnectUiState.Declined(request = firstPhoneConfirmRequest),
                actual = viewModel.uiState.value,
            )
        }
    }
}
