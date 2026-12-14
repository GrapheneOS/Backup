package app.grapheneos.backup.ui.connect.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.grapheneos.backup.source.d2d.data.PhoneConnectionSource
import app.grapheneos.backup.source.d2d.data.model.PhoneConnectionEvent
import app.grapheneos.backup.source.d2d.data.model.PhoneId
import app.grapheneos.backup.source.d2d.data.model.SourcePhone
import app.grapheneos.backup.ui.connect.screen.model.ConnectEffect
import app.grapheneos.backup.ui.connect.screen.model.ConnectUiState
import app.grapheneos.backup.ui.connect.screen.model.TransferStage
import kotlin.time.Duration.Companion.seconds
import kotlinx.collections.immutable.toPersistentList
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
    private val mainDispatcher: CoroutineDispatcher,
) : ViewModel(),
    ConnectScreenModel {

    private val _uiState = MutableStateFlow<ConnectUiState>(ConnectUiState.Searching)
    override val uiState: StateFlow<ConnectUiState> = _uiState.asStateFlow()

    private val _effects = Channel<ConnectEffect>(Channel.BUFFERED)
    override val effects: Flow<ConnectEffect> = _effects.receiveAsFlow()

    private var phonesOnCable = emptyList<SourcePhone>()

    private var searchTimeout: Job? = null

    init {
        viewModelScope.launch(mainDispatcher) {
            phoneConnectionSource.observeEvents().collect { event -> onConnectionEvent(event) }
        }

        startSearch()
    }

    override fun onPhoneClick(phone: SourcePhone) {
        _uiState.updateFrom<ConnectUiState.Choose> { choice ->
            val selected = choice.phones.find { it.id == phone.id } ?: choice.selected

            choice.copy(selected = selected)
        }
    }

    override fun onContinueClick() {
        val choice = _uiState.value as? ConnectUiState.Choose

        if (choice != null) {
            requestPermission(
                request = ConnectUiState.Permission(
                    phone = choice.selected,
                    next = TransferStage.Confirm,
                ),
            )
        }
    }

    override fun onAllowAgainClick() {
        val request = when (val current = _uiState.value) {
            is ConnectUiState.AccessAgain -> current.request
            is ConnectUiState.Declined -> current.request
            else -> null
        }

        if (request == null) return

        when {
            phonesOnCable.any { it.id == request.phone.id } -> requestPermission(request = request)
            else -> startSearch()
        }
    }

    override fun onCheckCableClick() {
        val request = (_uiState.value as? ConnectUiState.Declined)?.request ?: return
        val declinedPhoneOnCable = phonesOnCable.any { it.id == request.phone.id }
        // A choice restarts at the confirm stage, and a phone that confirmed won't confirm again.
        val choiceLeft = request.next == TransferStage.Confirm && phonesOnCable.size > 1

        when {
            !declinedPhoneOnCable -> startSearch()
            choiceLeft -> _uiState.update { current -> current.toChoice(phones = phonesOnCable) }
            else -> requestPermission(request = request)
        }
    }

    override fun onSearchAgainClick() {
        if (_uiState.value == ConnectUiState.NotFound) {
            startSearch()
        }
    }

    private fun startSearch() {
        _uiState.update { ConnectUiState.Searching }

        // A phone that stayed on the cable sends no new discovery, so the search finds it at once.
        when {
            phonesOnCable.isNotEmpty() -> showPhonesOnCable()

            else -> {
                searchTimeout = viewModelScope.launch(mainDispatcher) {
                    delay(SEARCH_TIMEOUT)
                    _uiState.compareAndSet(
                        expect = ConnectUiState.Searching,
                        update = ConnectUiState.NotFound,
                    )
                }
            }
        }
    }

    private fun onConnectionEvent(event: PhoneConnectionEvent) {
        when (event) {
            is PhoneConnectionEvent.Discovery -> onDiscovery(phones = event.phones)

            is PhoneConnectionEvent.PermissionResult -> {
                _uiState.updateFrom<ConnectUiState.Permission> { request ->
                    request.withResult(id = event.id, granted = event.granted)
                }
            }

            is PhoneConnectionEvent.PhoneAccepted -> {
                _uiState.updateFrom<ConnectUiState.Connected> { connected ->
                    connected.withPhoneAccepted(id = event.id)
                }
            }

            is PhoneConnectionEvent.Reconnected -> {
                onReconnected(previousId = event.previousId, phone = event.phone)
            }

            is PhoneConnectionEvent.InventoryReady -> {
                if (_uiState.value.isReadingInventory(phoneId = event.id)) {
                    _effects.trySend(ConnectEffect.InventoryReady)
                }
            }
        }
    }

    private fun onDiscovery(phones: List<SourcePhone>) {
        phonesOnCable = phones.distinctBy(SourcePhone::id)

        if (_uiState.value.isSearching()) {
            showPhonesOnCable()
        }
    }

    private fun onReconnected(previousId: PhoneId, phone: SourcePhone) {
        val current = _uiState.value
        val updated = current.withReconnected(previousId = previousId, phone = phone)

        _uiState.update { updated }

        // A prompt that is still open asks about the previous id, which can no longer answer.
        if (updated is ConnectUiState.Permission && updated != current) {
            phoneConnectionSource.requestPermission(phoneId = updated.phone.id)
        }

        onDiscovery(phones = phonesOnCable.withReconnected(previousId = previousId, phone = phone))
    }

    private fun showPhonesOnCable() {
        searchTimeout?.cancel()

        when (phonesOnCable.size) {
            0 -> _uiState.update { ConnectUiState.NotFound }

            1 -> {
                requestPermission(
                    request = ConnectUiState.Permission(
                        phone = phonesOnCable.first(),
                        next = TransferStage.Confirm,
                    ),
                )
            }

            else -> _uiState.update { current -> current.toChoice(phones = phonesOnCable) }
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

private inline fun <reified T : ConnectUiState> MutableStateFlow<ConnectUiState>.updateFrom(
    transform: (T) -> ConnectUiState,
) {
    update { current ->
        when (current) {
            is T -> transform(current)
            else -> current
        }
    }
}

/** Whether a phone can still be picked, so a new discovery replaces this state. */
private fun ConnectUiState.isSearching(): Boolean {
    return when (this) {
        ConnectUiState.Searching,
        ConnectUiState.NotFound,
        is ConnectUiState.Choose,
        -> true

        else -> false
    }
}

private fun ConnectUiState.toChoice(phones: List<SourcePhone>): ConnectUiState.Choose {
    val previous = when (this) {
        is ConnectUiState.Choose -> selected.id
        is ConnectUiState.Declined -> request.phone.id
        else -> null
    }

    return ConnectUiState.Choose(
        phones = phones.toPersistentList(),
        selected = phones.find { it.id == previous } ?: phones.first(),
    )
}

private fun ConnectUiState.Permission.withResult(id: PhoneId, granted: Boolean): ConnectUiState {
    return when {
        phone.id != id -> this
        granted -> ConnectUiState.Connected(phone = phone, stage = next)
        else -> ConnectUiState.Declined(request = this)
    }
}

private fun ConnectUiState.Connected.withPhoneAccepted(id: PhoneId): ConnectUiState {
    return when (phone.id) {
        id -> copy(stage = TransferStage.Reading)
        else -> this
    }
}

private fun SourcePhone.withReconnected(previousId: PhoneId, phone: SourcePhone): SourcePhone {
    return when (id) {
        previousId -> phone
        else -> this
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

private fun ConnectUiState.withReconnected(
    previousId: PhoneId,
    phone: SourcePhone,
): ConnectUiState {
    val swap = { current: SourcePhone ->
        current.withReconnected(previousId = previousId, phone = phone)
    }

    return when (this) {
        is ConnectUiState.Choose -> {
            copy(phones = phones.map(swap).toPersistentList(), selected = swap(selected))
        }

        is ConnectUiState.Permission -> copy(phone = swap(this.phone))

        is ConnectUiState.Declined -> copy(request = request.copy(phone = swap(request.phone)))

        is ConnectUiState.AccessAgain -> copy(request = request.copy(phone = swap(request.phone)))

        is ConnectUiState.Connected -> toAccessAgain(previousId = previousId, phone = phone)

        else -> this
    }
}

private fun ConnectUiState.Connected.toAccessAgain(
    previousId: PhoneId,
    phone: SourcePhone,
): ConnectUiState {
    return when (this.phone.id) {
        previousId -> {
            ConnectUiState.AccessAgain(
                request = ConnectUiState.Permission(phone = phone, next = stage),
            )
        }

        else -> this
    }
}

private fun ConnectUiState.isReadingInventory(phoneId: PhoneId): Boolean {
    return when (this) {
        is ConnectUiState.Connected -> phone.id == phoneId && stage == TransferStage.Reading
        else -> false
    }
}
