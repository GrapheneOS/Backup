package app.grapheneos.backup.ui.connect.screen

import app.grapheneos.backup.source.d2d.data.model.PhoneConnectionEvent
import app.grapheneos.backup.ui.connect.screen.model.ConnectUiState
import app.grapheneos.backup.ui.testutil.runViewModelTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent

internal class ConnectViewModelConfirmedTest {
    @Test
    fun searchAgain_confirmedPhoneDeclinedAfterTimeout_resumesReading(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val source = createPhoneConnectionSource(events = events)
            val viewModel = createConnectViewModel(dispatcher = dispatcher, source = source)
            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            declineAfterConfirm(events = events, viewModel = viewModel)

            viewModel.onCheckCableClick()
            advanceTimeBy(SEARCH_TIMEOUT)
            runCurrent()
            source.answerSearchAgain(events = events, phones = listOf(secondPhone))
            viewModel.onSearchAgainClick()
            events.send(PhoneConnectionEvent.PermissionResult(id = secondPhone.id, granted = true))
            runCurrent()

            assertEquals(
                expected = ConnectUiState.Reading(phone = secondPhone),
                actual = viewModel.uiState.value,
            )
        }
    }

    @Test
    fun discovery_otherPhoneLeavesAfterCheckCable_resumesReading(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)
            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone, thirdPhone)))
            runCurrent()
            viewModel.onContinueClick()
            declineAfterConfirm(events = events, viewModel = viewModel)

            viewModel.onCheckCableClick()
            events.send(PhoneConnectionEvent.Discovery(phones = listOf(secondPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = secondPhone.id, granted = true))
            runCurrent()

            assertEquals(
                expected = ConnectUiState.Reading(phone = secondPhone),
                actual = viewModel.uiState.value,
            )
        }
    }

    @Test
    fun discovery_confirmedPhoneListedAfterOther_resumesReading(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)
            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone, thirdPhone)))
            runCurrent()
            viewModel.onContinueClick()
            declineAfterConfirm(events = events, viewModel = viewModel)

            viewModel.onCheckCableClick()
            events.send(PhoneConnectionEvent.Discovery(phones = listOf(thirdPhone, secondPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = secondPhone.id, granted = true))
            runCurrent()

            assertEquals(
                expected = ConnectUiState.Reading(phone = secondPhone),
                actual = viewModel.uiState.value,
            )
        }
    }

    @Test
    fun allowAgain_confirmedPhoneReplugged_asksToConfirmAgain(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)
            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = true))
            events.send(PhoneConnectionEvent.PhoneAccepted(id = firstPhone.id))
            events.send(reconnectedAsSecondPhone)

            events.send(PhoneConnectionEvent.Discovery(phones = emptyList()))
            events.send(PhoneConnectionEvent.Discovery(phones = listOf(secondPhone)))
            runCurrent()
            viewModel.onAllowAgainClick()
            events.send(PhoneConnectionEvent.PermissionResult(id = secondPhone.id, granted = true))
            runCurrent()

            assertEquals(
                expected = ConnectUiState.Confirm(phone = secondPhone),
                actual = viewModel.uiState.value,
            )
        }
    }

    private suspend fun TestScope.declineAfterConfirm(
        events: Channel<PhoneConnectionEvent>,
        viewModel: ConnectViewModel,
    ) {
        events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = true))
        events.send(PhoneConnectionEvent.PhoneAccepted(id = firstPhone.id))
        events.send(reconnectedAsSecondPhone)
        runCurrent()
        viewModel.onAllowAgainClick()
        events.send(PhoneConnectionEvent.PermissionResult(id = secondPhone.id, granted = false))
        runCurrent()
    }
}
