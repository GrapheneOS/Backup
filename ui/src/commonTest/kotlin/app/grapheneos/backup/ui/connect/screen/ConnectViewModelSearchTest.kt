package app.grapheneos.backup.ui.connect.screen

import app.grapheneos.backup.ui.connect.data.model.PhoneConnectionEvent
import app.grapheneos.backup.ui.connect.screen.model.ConnectUiState
import app.grapheneos.backup.ui.testutil.runViewModelTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent

internal class ConnectViewModelSearchTest {
    @Test
    fun uiState_beforeSearchTimeout_isSearching(): TestResult {
        return runViewModelTest { dispatcher ->
            val viewModel = createConnectViewModel(dispatcher = dispatcher)

            advanceTimeBy(SEARCH_TIMEOUT - 1.milliseconds)
            runCurrent()

            assertEquals(expected = ConnectUiState.Searching, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun searchTimeout_noPhoneFound_showsNotFound(): TestResult {
        return runViewModelTest { dispatcher ->
            val viewModel = createConnectViewModel(dispatcher = dispatcher)

            advanceTimeBy(SEARCH_TIMEOUT)
            runCurrent()

            assertEquals(expected = ConnectUiState.NotFound, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun searchTimeout_previousSearchAfterRetry_keepsSearching(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            advanceTimeBy(HALF_SEARCH_TIMEOUT)
            events.send(PhoneConnectionEvent.Discovery(phones = emptyList()))
            runCurrent()
            viewModel.onSearchAgainClick()
            advanceTimeBy(HALF_SEARCH_TIMEOUT)
            runCurrent()

            assertEquals(expected = ConnectUiState.Searching, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun searchTimeout_retriedSearch_showsNotFound(): TestResult {
        return runViewModelTest { dispatcher ->
            val viewModel = createConnectViewModel(dispatcher = dispatcher)

            advanceTimeBy(SEARCH_TIMEOUT)
            runCurrent()
            viewModel.onSearchAgainClick()
            advanceTimeBy(SEARCH_TIMEOUT)
            runCurrent()

            assertEquals(expected = ConnectUiState.NotFound, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun discovery_noPhones_showsNotFound(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = emptyList()))
            runCurrent()

            assertEquals(expected = ConnectUiState.NotFound, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun discovery_onePhone_requestsPermission(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            runCurrent()

            assertEquals(expected = firstPhoneConfirmRequest, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun discovery_afterNotFound_requestsPermission(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            advanceTimeBy(SEARCH_TIMEOUT)
            runCurrent()
            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            runCurrent()

            assertEquals(expected = firstPhoneConfirmRequest, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun onSearchAgainClick_notFound_restartsSearch(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = emptyList()))
            runCurrent()
            viewModel.onSearchAgainClick()

            assertEquals(expected = ConnectUiState.Searching, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun onSearchAgainClick_permissionRequested_isIgnored(): TestResult {
        return runViewModelTest { dispatcher ->
            val events = phoneConnectionEvents()
            val viewModel = createConnectViewModel(dispatcher = dispatcher, events = events)

            events.send(PhoneConnectionEvent.Discovery(phones = listOf(firstPhone)))
            runCurrent()
            viewModel.onSearchAgainClick()

            assertEquals(expected = firstPhoneConfirmRequest, actual = viewModel.uiState.value)
        }
    }

    private companion object {
        private val SEARCH_TIMEOUT = 30.seconds
        private val HALF_SEARCH_TIMEOUT = SEARCH_TIMEOUT / 2
    }
}
