package app.grapheneos.backup.ui.connect.screen

import app.grapheneos.backup.source.d2d.data.model.PhoneConnectionEvent
import app.grapheneos.backup.ui.connect.screen.model.ConnectUiState
import app.grapheneos.backup.ui.testutil.runViewModelTest
import dev.mokkery.verify
import dev.mokkery.verify.VerifyMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent

/** The user allowed access to a phone that switches its USB mode first. */
internal class ConnectViewModelSwitchTest {
    private val events = phoneConnectionEvents()

    @Test
    fun switchStarted_requestedPhone_showsSwitching(): TestResult {
        return runViewModelTest { dispatcher ->
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            startSwitch()
            runCurrent()

            assertEquals(
                expected = ConnectUiState.Switching(request = firstPhoneConfirmRequest),
                actual = viewModel.uiState.value,
            )
        }
    }

    @Test
    fun reconnected_switching_asksForAccessAgain(): TestResult {
        return runViewModelTest { dispatcher ->
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            startSwitch()
            events.send(reconnectedAsSecondPhone)
            runCurrent()

            assertEquals(
                expected = ConnectUiState.AccessAgain(request = secondPhoneConfirmRequest),
                actual = viewModel.uiState.value,
            )
        }
    }

    @Test
    fun reconnected_switchingWithAccess_waitsForConfirmation(): TestResult {
        return runViewModelTest { dispatcher ->
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            startSwitch()
            events.send(reconnectedAsAllowedSecondPhone)
            events.send(PhoneConnectionEvent.Discovery(phones = listOf(secondPhone)))
            runCurrent()

            assertEquals(
                expected = ConnectUiState.Confirm(phone = secondPhone),
                actual = viewModel.uiState.value,
            )
        }
    }

    @Test
    fun reconnected_switching_opensNoPromptByItself(): TestResult {
        return runViewModelTest { dispatcher ->
            val source = createPhoneConnectionSource(events = events)
            createConnectViewModel(dispatcher = dispatcher, source = source)

            startSwitch()
            events.send(reconnectedAsSecondPhone)
            runCurrent()

            verify(VerifyMode.exactly(0)) { source.requestPermission(phoneId = secondPhone.id) }
        }
    }

    @Test
    fun discovery_switchingPhoneGone_restartsSearch(): TestResult {
        return runViewModelTest { dispatcher ->
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            startSwitch()
            events.send(PhoneConnectionEvent.Discovery(phones = emptyList()))
            runCurrent()

            assertEquals(expected = ConnectUiState.Searching, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun onSearchAgainClick_phoneCouldNotSwitch_searchesForItAgain(): TestResult {
        return runViewModelTest { dispatcher ->
            val source = createPhoneConnectionSource(events = events)
            val viewModel = createConnectViewModel(dispatcher = dispatcher, source = source)

            startSwitch()
            events.send(PhoneConnectionEvent.Discovery(phones = emptyList()))
            advanceTimeBy(SEARCH_TIMEOUT)
            runCurrent()
            viewModel.onSearchAgainClick()

            verify(VerifyMode.exactly(1)) { source.searchAgain() }
        }
    }

    @Test
    fun onSearchAgainClick_phoneCouldNotSwitchNextToOther_showsChoice(): TestResult {
        return runViewModelTest { dispatcher ->
            val source = createPhoneConnectionSource(events = events)
            val viewModel = createConnectViewModel(dispatcher = dispatcher, source = source)

            startSwitch()
            events.send(PhoneConnectionEvent.Discovery(phones = listOf(secondPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = secondPhone.id, granted = false))
            runCurrent()
            viewModel.onCheckCableClick()
            advanceTimeBy(SEARCH_TIMEOUT)
            runCurrent()
            source.answerSearchAgain(events = events, phones = listOf(firstPhone, secondPhone))
            viewModel.onSearchAgainClick()
            runCurrent()

            assertEquals(
                expected = ConnectUiState.Choose(
                    phones = persistentListOf(firstPhone, secondPhone),
                    selected = firstPhone,
                ),
                actual = viewModel.uiState.value,
            )
        }
    }

    @Test
    fun discovery_switchingPhoneGoneWithOtherOnCable_requestsOtherPhone(): TestResult {
        return runViewModelTest { dispatcher ->
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            startSwitch()
            events.send(PhoneConnectionEvent.Discovery(phones = listOf(secondPhone)))
            runCurrent()

            assertEquals(expected = secondPhoneConfirmRequest, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun discovery_switchingPhoneStillListed_keepsSwitching(): TestResult {
        return runViewModelTest { dispatcher ->
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            startSwitch()
            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone, secondPhone)))
            runCurrent()

            assertEquals(
                expected = ConnectUiState.Switching(request = firstPhoneConfirmRequest),
                actual = viewModel.uiState.value,
            )
        }
    }

    private suspend fun startSwitch() {
        events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
        events.send(PhoneConnectionEvent.SwitchStarted(id = firstPhone.id))
    }
}
