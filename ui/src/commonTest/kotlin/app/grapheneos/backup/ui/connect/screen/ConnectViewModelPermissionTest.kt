package app.grapheneos.backup.ui.connect.screen

import app.cash.turbine.test
import app.grapheneos.backup.ui.connect.data.model.PhoneConnectionEvent
import app.grapheneos.backup.ui.connect.screen.model.ConnectEffect
import app.grapheneos.backup.ui.connect.screen.model.ConnectUiState
import app.grapheneos.backup.ui.connect.screen.model.TransferStage
import app.grapheneos.backup.ui.testutil.runViewModelTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.runCurrent

internal class ConnectViewModelPermissionTest {
    @Test
    fun permissionResult_granted_waitsForConfirmation(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = true))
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
    fun permissionResult_denied_showsDeclined(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = false))
            runCurrent()

            assertEquals(
                expected = ConnectUiState.Declined(request = firstPhoneConfirmRequest),
                actual = viewModel.uiState.value,
            )
        }
    }

    @Test
    fun permissionResult_otherPhone_isIgnored(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = secondPhone.id, granted = true))
            runCurrent()

            assertEquals(expected = firstPhoneConfirmRequest, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun reconnected_waitingForAnswer_showsRequestForNewPhone(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(reconnectedAsSecondPhone)
            runCurrent()

            assertEquals(expected = secondPhoneConfirmRequest, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun permissionResult_previousPhoneAfterReconnect_isIgnored(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(reconnectedAsSecondPhone)
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = true))
            runCurrent()

            assertEquals(expected = secondPhoneConfirmRequest, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun permissionResult_newPhoneAfterReconnect_waitsForConfirmation(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(reconnectedAsSecondPhone)
            events.send(PhoneConnectionEvent.PermissionResult(id = secondPhone.id, granted = true))
            runCurrent()

            assertEquals(
                expected = ConnectUiState.Connected(
                    phone = secondPhone,
                    stage = TransferStage.Confirm,
                ),
                actual = viewModel.uiState.value,
            )
        }
    }

    @Test
    fun phoneAccepted_waitingForConfirmation_startsReading(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = true))
            events.send(PhoneConnectionEvent.PhoneAccepted(id = firstPhone.id))
            runCurrent()

            assertEquals(
                expected = ConnectUiState.Connected(
                    phone = firstPhone,
                    stage = TransferStage.Reading,
                ),
                actual = viewModel.uiState.value,
            )
        }
    }

    @Test
    fun phoneAccepted_otherPhone_keepsWaitingForConfirmation(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = true))
            events.send(PhoneConnectionEvent.PhoneAccepted(id = secondPhone.id))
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
    fun inventoryReady_reading_sendsInventoryReadyEffect(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = true))
            events.send(PhoneConnectionEvent.PhoneAccepted(id = firstPhone.id))
            events.send(PhoneConnectionEvent.InventoryReady(id = firstPhone.id))
            runCurrent()

            viewModel.effects.test {
                assertEquals(expected = ConnectEffect.InventoryReady, actual = awaitItem())
            }
        }
    }

    @Test
    fun inventoryReady_waitingForConfirmation_sendsNoEffect(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            events.send(PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = true))
            events.send(PhoneConnectionEvent.InventoryReady(id = firstPhone.id))
            runCurrent()

            viewModel.effects.test {
                expectNoEvents()
            }
        }
    }
}
