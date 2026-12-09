package app.grapheneos.backup.ui.connect.screen

import app.cash.turbine.test
import app.grapheneos.backup.ui.connect.data.model.PhoneConnectionEvent
import app.grapheneos.backup.ui.connect.screen.model.ConnectUiState
import app.grapheneos.backup.ui.connect.screen.model.TransferStage
import app.grapheneos.backup.ui.testutil.runViewModelTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.runCurrent

internal class ConnectViewModelReconnectTest {
    @Test
    fun reconnected_waitingForConfirmation_asksForAccessToConfirm(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = true))
            events.send(reconnectedAsSecondPhone)
            runCurrent()

            assertEquals(
                expected = ConnectUiState.AccessAgain(request = secondPhoneConfirmRequest),
                actual = viewModel.uiState.value,
            )
        }
    }

    @Test
    fun reconnected_reading_asksForAccessToRead(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = true))
            events.send(PhoneConnectionEvent.PhoneAccepted(id = firstPhone.id))
            events.send(reconnectedAsSecondPhone)
            runCurrent()

            assertEquals(
                expected = ConnectUiState.AccessAgain(request = secondPhoneReadRequest),
                actual = viewModel.uiState.value,
            )
        }
    }

    @Test
    fun reconnected_otherPhone_isIgnored(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)
            val reconnected = PhoneConnectionEvent.Reconnected(
                previousId = thirdPhone.id,
                phone = secondPhone,
            )

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = true))
            events.send(reconnected)
            runCurrent()

            assertEquals(
                expected = ConnectUiState.Connected(
                    phone = firstPhone,
                    stage = TransferStage.Confirm,
                ),
                actual = viewModel.uiState.value,
            )
        }
    }

    @Test
    fun onAllowAgainClick_accessAgain_requestsPermissionForNewPhone(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = true))
            events.send(PhoneConnectionEvent.PhoneAccepted(id = firstPhone.id))
            events.send(reconnectedAsSecondPhone)
            runCurrent()
            viewModel.onAllowAgainClick()

            assertEquals(expected = secondPhoneReadRequest, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun permissionResult_grantedAfterReconnect_resumesReading(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = true))
            events.send(PhoneConnectionEvent.PhoneAccepted(id = firstPhone.id))
            events.send(reconnectedAsSecondPhone)
            runCurrent()
            viewModel.onAllowAgainClick()
            events.send(PhoneConnectionEvent.PermissionResult(id = secondPhone.id, granted = true))
            runCurrent()

            assertEquals(
                expected = ConnectUiState.Connected(
                    phone = secondPhone,
                    stage = TransferStage.Reading,
                ),
                actual = viewModel.uiState.value,
            )
        }
    }

    @Test
    fun permissionResult_deniedAfterReconnect_keepsReadingRequest(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = true))
            events.send(PhoneConnectionEvent.PhoneAccepted(id = firstPhone.id))
            events.send(reconnectedAsSecondPhone)
            runCurrent()
            viewModel.onAllowAgainClick()
            events.send(PhoneConnectionEvent.PermissionResult(id = secondPhone.id, granted = false))
            runCurrent()

            assertEquals(
                expected = ConnectUiState.Declined(request = secondPhoneReadRequest),
                actual = viewModel.uiState.value,
            )
        }
    }

    @Test
    fun inventoryReady_previousPhone_sendsNoEffect(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = true))
            events.send(PhoneConnectionEvent.PhoneAccepted(id = firstPhone.id))
            events.send(reconnectedAsSecondPhone)
            runCurrent()
            viewModel.onAllowAgainClick()
            events.send(PhoneConnectionEvent.PermissionResult(id = secondPhone.id, granted = true))
            events.send(PhoneConnectionEvent.InventoryReady(id = firstPhone.id))
            runCurrent()

            viewModel.effects.test {
                expectNoEvents()
            }
        }
    }

    @Test
    fun onAllowAgainClick_accessAgainReconnectedAgain_requestsReadingFromLatestPhone(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = true))
            events.send(PhoneConnectionEvent.PhoneAccepted(id = firstPhone.id))
            events.send(reconnectedAsSecondPhone)
            events.send(reconnectedAsThirdPhone)
            runCurrent()
            viewModel.onAllowAgainClick()

            assertEquals(expected = thirdPhoneReadRequest, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun onAllowAgainClick_declinedThenReconnected_requestsReadingFromNewPhone(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = true))
            events.send(PhoneConnectionEvent.PhoneAccepted(id = firstPhone.id))
            events.send(reconnectedAsSecondPhone)
            runCurrent()
            viewModel.onAllowAgainClick()
            events.send(PhoneConnectionEvent.PermissionResult(id = secondPhone.id, granted = false))
            events.send(reconnectedAsThirdPhone)
            runCurrent()
            viewModel.onAllowAgainClick()

            assertEquals(expected = thirdPhoneReadRequest, actual = viewModel.uiState.value)
        }
    }

    private companion object {
        private val thirdPhoneReadRequest = ConnectUiState.Permission(
            phone = thirdPhone,
            next = TransferStage.Reading,
        )
    }
}
