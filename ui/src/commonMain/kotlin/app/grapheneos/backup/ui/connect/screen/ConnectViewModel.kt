package app.grapheneos.backup.ui.connect.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.grapheneos.backup.source.d2d.data.PhoneConnectionSource
import app.grapheneos.backup.source.d2d.data.model.PhoneConnectionEvent
import app.grapheneos.backup.source.d2d.data.model.PhoneId
import app.grapheneos.backup.source.d2d.data.model.SourcePhone
import app.grapheneos.backup.ui.connect.screen.model.ConnectEffect
import app.grapheneos.backup.ui.connect.screen.model.ConnectUiState
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal interface ConnectScreenModel {
    val uiState: StateFlow<ConnectUiState>
    val effects: Flow<ConnectEffect>

    fun onPhoneClick(phone: SourcePhone)
    fun onContinueClick()
    fun onAllowAgainClick()
    fun onCheckCableClick()
    fun onSearchAgainClick()
}

internal class ConnectViewModel(
    private val phoneConnectionSource: PhoneConnectionSource,
    private val reducer: ConnectReducer,
    private val mainDispatcher: CoroutineDispatcher,
) : ViewModel(),
    ConnectScreenModel {

    private val _uiState = MutableStateFlow<ConnectUiState>(ConnectUiState.Searching)
    override val uiState: StateFlow<ConnectUiState> = _uiState.asStateFlow()

    private val _effects = Channel<ConnectEffect>(Channel.BUFFERED)
    override val effects: Flow<ConnectEffect> = _effects.receiveAsFlow()

    private var phonesOnCable = emptyList<SourcePhone>()

    // A phone that confirmed won't confirm again until it leaves the cable.
    private var confirmedPhoneId: PhoneId? = null

    private var searchTimeout: Job? = null

    init {
        viewModelScope.launch(mainDispatcher) {
            phoneConnectionSource.observeEvents().collect { event -> onConnectionEvent(event) }
        }

        startSearch()
    }

    override fun onPhoneClick(phone: SourcePhone) {
        _uiState.update { current -> reducer.onPhoneClick(state = current, phone = phone) }
    }

    override fun onContinueClick() {
        val choice = _uiState.value as? ConnectUiState.Choose

        if (choice != null) {
            requestPermission(
                request = reducer.toPermission(
                    phone = choice.selected,
                    confirmedPhoneId = confirmedPhoneId,
                ),
            )
        }
    }

    override fun onAllowAgainClick() {
        val request = when (val current = _uiState.value) {
            // Android can close its prompt without an answer, for example when another app covers it
            // and the user then goes Home.
            is ConnectUiState.Permission -> current
            is ConnectUiState.AccessAgain -> current.request
            is ConnectUiState.Declined -> current.request
            else -> null
        }

        if (request == null) return

        when {
            request.phone.isIn(phones = phonesOnCable) -> {
                // A phone that left the cable since this request was made has to confirm again.
                requestPermission(
                    request = reducer.toPermission(
                        phone = request.phone,
                        confirmedPhoneId = confirmedPhoneId,
                    ),
                )
            }

            else -> startSearch()
        }
    }

    override fun onCheckCableClick() {
        val request = (_uiState.value as? ConnectUiState.Declined)?.request ?: return
        // A phone that confirmed is mid-transfer, so wait for it instead of offering a choice.
        val confirmed = request.phone.id == confirmedPhoneId
        val choiceLeft = !confirmed && phonesOnCable.size > 1

        when {
            !request.phone.isIn(phones = phonesOnCable) -> startSearch()

            choiceLeft -> {
                _uiState.update { current ->
                    reducer.toChoice(state = current, phones = phonesOnCable)
                }
            }

            // The phone that declined is still there, so wait until the cable is plugged in again.
            else -> waitForDiscovery()
        }
    }

    override fun onSearchAgainClick() {
        if (_uiState.value != ConnectUiState.NotFound) return

        // The source answers with a discovery, which may also list a phone that is not in
        // phonesOnCable because it couldn't switch its USB mode.
        waitForDiscovery()
        phoneConnectionSource.searchAgain()
    }

    private fun waitForDiscovery() {
        _uiState.update { ConnectUiState.Searching }
        searchTimeout?.cancel()

        searchTimeout = viewModelScope.launch(mainDispatcher) {
            delay(SEARCH_TIMEOUT)
            _uiState.compareAndSet(
                expect = ConnectUiState.Searching,
                update = ConnectUiState.NotFound,
            )
        }
    }

    private fun onConnectionEvent(event: PhoneConnectionEvent) {
        when (event) {
            is PhoneConnectionEvent.Discovery -> onDiscovery(phones = event.phones)

            is PhoneConnectionEvent.PermissionResult -> {
                _uiState.update { current ->
                    reducer.onPermissionResult(state = current, event = event)
                }
            }

            is PhoneConnectionEvent.SwitchStarted -> {
                _uiState.update { current ->
                    reducer.onSwitchStarted(state = current, event = event)
                }
            }

            is PhoneConnectionEvent.PhoneAccepted -> {
                val current = _uiState.value
                val updated = reducer.onPhoneAccepted(state = current, event = event)

                _uiState.update { updated }

                if (current is ConnectUiState.Confirm && updated is ConnectUiState.Reading) {
                    confirmedPhoneId = updated.phone.id
                }
            }

            is PhoneConnectionEvent.Reconnected -> onReconnected(event = event)

            is PhoneConnectionEvent.InventoryReady -> {
                if (_uiState.value.isReading(phoneId = event.id)) {
                    _effects.trySend(ConnectEffect.InventoryReady)
                }
            }
        }
    }

    private fun onDiscovery(phones: List<SourcePhone>) {
        phonesOnCable = phones.distinctBy(SourcePhone::id)

        if (phonesOnCable.none { it.id == confirmedPhoneId }) {
            confirmedPhoneId = null
        }

        if (_uiState.value.acceptsDiscovery(phones = phonesOnCable)) {
            startSearch()
        }
    }

    private fun onReconnected(event: PhoneConnectionEvent.Reconnected) {
        val current = _uiState.value
        val updated = reducer.onReconnected(state = current, event = event)

        _uiState.update { updated }

        if (confirmedPhoneId == event.previousId) {
            confirmedPhoneId = event.phone.id
        }

        // A prompt that is still open asks about the previous id, which can no longer answer.
        if (updated is ConnectUiState.Permission && updated != current) {
            phoneConnectionSource.requestPermission(phoneId = updated.phone.id)
        }

        onDiscovery(
            phones = phonesOnCable.withReconnected(
                previousId = event.previousId,
                phone = event.phone,
            ),
        )
    }

    // A phone that stays on the cable may cause no new discovery, so look in the last one.
    private fun startSearch() {
        searchTimeout?.cancel()

        // A phone that confirmed is mid-transfer, so it goes on before any other phone is offered.
        val phone =
            phonesOnCable.firstOrNull { it.id == confirmedPhoneId } ?: phonesOnCable.singleOrNull()

        when {
            phone != null -> {
                requestPermission(
                    request = reducer.toPermission(
                        phone = phone,
                        confirmedPhoneId = confirmedPhoneId,
                    ),
                )
            }

            phonesOnCable.isEmpty() -> waitForDiscovery()

            else -> {
                _uiState.update { current ->
                    reducer.toChoice(state = current, phones = phonesOnCable)
                }
            }
        }
    }

    private fun requestPermission(request: ConnectUiState.Permission) {
        _uiState.update { request }
        phoneConnectionSource.requestPermission(phoneId = request.phone.id)
    }

    private companion object {
        private val SEARCH_TIMEOUT = 30.seconds
    }
}

private fun List<SourcePhone>.withReconnected(
    previousId: PhoneId,
    phone: SourcePhone,
): List<SourcePhone> {
    val replaced = map { current ->
        current.withReconnected(previousId = previousId, phone = phone)
    }

    return (replaced + phone).distinctBy(SourcePhone::id)
}

private fun SourcePhone.isIn(phones: List<SourcePhone>): Boolean {
    return phones.any { it.id == id }
}

// A search goes on when the last phone leaves; a step with a phone restarts it when that one does.
private fun ConnectUiState.acceptsDiscovery(phones: List<SourcePhone>): Boolean {
    return when (this) {
        ConnectUiState.Searching,
        ConnectUiState.NotFound,
        -> phones.isNotEmpty()

        is ConnectUiState.Choose -> true
        is ConnectUiState.Permission -> !phone.isIn(phones = phones)
        is ConnectUiState.Switching -> !request.phone.isIn(phones = phones)
        is ConnectUiState.Confirm -> !phone.isIn(phones = phones)
        is ConnectUiState.Reading -> !phone.isIn(phones = phones)

        // The user leaves these steps with their own action, which checks the cable.
        is ConnectUiState.Declined,
        is ConnectUiState.AccessAgain,
        -> false
    }
}

private fun ConnectUiState.isReading(phoneId: PhoneId): Boolean {
    return when (this) {
        is ConnectUiState.Reading -> phone.id == phoneId

        ConnectUiState.Searching,
        ConnectUiState.NotFound,
        is ConnectUiState.Choose,
        is ConnectUiState.Permission,
        is ConnectUiState.Switching,
        is ConnectUiState.Declined,
        is ConnectUiState.Confirm,
        is ConnectUiState.AccessAgain,
        -> false
    }
}
