package app.grapheneos.backup.ui.connect.screen

import app.grapheneos.backup.ui.connect.data.model.PhoneConnectionEvent
import app.grapheneos.backup.ui.connect.screen.model.ConnectUiState
import app.grapheneos.backup.ui.testutil.runViewModelTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.runCurrent

internal class ConnectViewModelChooseTest {
    @Test
    fun discovery_severalPhones_selectsFirstPhone(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone, secondPhone)))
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
    fun discovery_duplicatePhones_listsEachPhoneOnce(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)
            val phones = listOf(firstPhone, secondPhone, secondPhone)

            events.send(PhoneConnectionEvent.Discovery(phones = phones))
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
    fun discovery_selectedPhoneStillListed_keepsSelection(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone, secondPhone)))
            runCurrent()
            viewModel.onPhoneClick(phone = secondPhone)
            events.send(PhoneConnectionEvent.Discovery(phones = listOf(thirdPhone, secondPhone)))
            runCurrent()

            assertEquals(
                expected = ConnectUiState.Choose(
                    phones = persistentListOf(thirdPhone, secondPhone),
                    selected = secondPhone,
                ),
                actual = viewModel.uiState.value,
            )
        }
    }

    @Test
    fun discovery_selectedPhoneGone_selectsFirstPhone(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone, secondPhone)))
            runCurrent()
            viewModel.onPhoneClick(phone = secondPhone)
            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone, thirdPhone)))
            runCurrent()

            assertEquals(
                expected = ConnectUiState.Choose(
                    phones = persistentListOf(firstPhone, thirdPhone),
                    selected = firstPhone,
                ),
                actual = viewModel.uiState.value,
            )
        }
    }

    @Test
    fun onPhoneClick_listedPhone_selectsPhone(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone, secondPhone)))
            runCurrent()
            viewModel.onPhoneClick(phone = secondPhone)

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
    fun onPhoneClick_unlistedPhone_keepsSelection(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone, secondPhone)))
            runCurrent()
            viewModel.onPhoneClick(phone = thirdPhone)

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
    fun onContinueClick_choose_requestsPermissionForSelectedPhone(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone, secondPhone)))
            runCurrent()
            viewModel.onPhoneClick(phone = secondPhone)
            viewModel.onContinueClick()

            assertEquals(expected = secondPhoneConfirmRequest, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun discovery_permissionRequested_isIgnored(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone, secondPhone)))
            runCurrent()
            viewModel.onContinueClick()
            events.send(PhoneConnectionEvent.Discovery(phones = emptyList()))
            runCurrent()

            assertEquals(expected = firstPhoneConfirmRequest, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun discovery_choiceShrinksToOnePhone_requestsPermissionForThatPhone(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone, secondPhone)))
            events.send(PhoneConnectionEvent.Discovery(phones = listOf(secondPhone)))
            runCurrent()

            assertEquals(expected = secondPhoneConfirmRequest, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun reconnected_selectedPhone_selectsReconnectedPhone(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone, secondPhone)))
            runCurrent()
            viewModel.onPhoneClick(phone = secondPhone)
            events.send(reconnectedAsThirdPhone)
            runCurrent()

            assertEquals(
                expected = ConnectUiState.Choose(
                    phones = persistentListOf(firstPhone, thirdPhone),
                    selected = thirdPhone,
                ),
                actual = viewModel.uiState.value,
            )
        }
    }
}
