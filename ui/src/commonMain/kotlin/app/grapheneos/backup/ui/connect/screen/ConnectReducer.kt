package app.grapheneos.backup.ui.connect.screen

import app.grapheneos.backup.source.d2d.data.model.PhoneConnectionEvent
import app.grapheneos.backup.source.d2d.data.model.PhoneId
import app.grapheneos.backup.source.d2d.data.model.SourcePhone
import app.grapheneos.backup.ui.connect.screen.model.ConnectUiState
import app.grapheneos.backup.ui.connect.screen.model.TransferStage
import kotlinx.collections.immutable.toPersistentList

internal interface ConnectReducer {
    fun onPhoneClick(
        state: ConnectUiState,
        phone: SourcePhone,
    ): ConnectUiState

    /** Keeps the phone selected before, or the declined one, if listed. [phones] isn't empty. */
    fun toChoice(
        state: ConnectUiState,
        phones: List<SourcePhone>,
    ): ConnectUiState.Choose

    /** Only [confirmedPhoneId], the phone that confirmed and stayed on the cable, skips confirming. */
    fun toPermission(
        phone: SourcePhone,
        confirmedPhoneId: PhoneId?,
    ): ConnectUiState.Permission

    fun onPermissionResult(
        state: ConnectUiState,
        event: PhoneConnectionEvent.PermissionResult,
    ): ConnectUiState

    fun onSwitchStarted(
        state: ConnectUiState,
        event: PhoneConnectionEvent.SwitchStarted,
    ): ConnectUiState

    fun onPhoneAccepted(
        state: ConnectUiState,
        event: PhoneConnectionEvent.PhoneAccepted,
    ): ConnectUiState

    fun onReconnected(
        state: ConnectUiState,
        event: PhoneConnectionEvent.Reconnected,
    ): ConnectUiState
}

internal class ConnectReducerImpl : ConnectReducer {
    override fun onPhoneClick(
        state: ConnectUiState,
        phone: SourcePhone,
    ): ConnectUiState {
        return when (state) {
            is ConnectUiState.Choose -> {
                val selected = state.phones.find { it.id == phone.id } ?: state.selected

                state.copy(selected = selected)
            }

            else -> state
        }
    }

    override fun toChoice(
        state: ConnectUiState,
        phones: List<SourcePhone>,
    ): ConnectUiState.Choose {
        val previous = when (state) {
            is ConnectUiState.Choose -> state.selected.id
            is ConnectUiState.Declined -> state.request.phone.id

            ConnectUiState.Searching,
            ConnectUiState.NotFound,
            is ConnectUiState.Permission,
            is ConnectUiState.Switching,
            is ConnectUiState.Confirm,
            is ConnectUiState.Reading,
            is ConnectUiState.AccessAgain,
            -> null
        }

        return ConnectUiState.Choose(
            phones = phones.toPersistentList(),
            selected = phones.find { it.id == previous } ?: phones.first(),
        )
    }

    override fun toPermission(
        phone: SourcePhone,
        confirmedPhoneId: PhoneId?,
    ): ConnectUiState.Permission {
        return ConnectUiState.Permission(
            phone = phone,
            next = when (phone.id) {
                confirmedPhoneId -> TransferStage.Reading
                else -> TransferStage.Confirm
            },
        )
    }

    override fun onPermissionResult(
        state: ConnectUiState,
        event: PhoneConnectionEvent.PermissionResult,
    ): ConnectUiState {
        return when (state) {
            is ConnectUiState.Permission -> state.withResult(id = event.id, granted = event.granted)
            else -> state
        }
    }

    override fun onSwitchStarted(
        state: ConnectUiState,
        event: PhoneConnectionEvent.SwitchStarted,
    ): ConnectUiState {
        return when (state) {
            is ConnectUiState.Permission -> state.withSwitchStarted(id = event.id)
            else -> state
        }
    }

    override fun onPhoneAccepted(
        state: ConnectUiState,
        event: PhoneConnectionEvent.PhoneAccepted,
    ): ConnectUiState {
        return when (state) {
            is ConnectUiState.Confirm -> state.withPhoneAccepted(id = event.id)
            else -> state
        }
    }

    override fun onReconnected(
        state: ConnectUiState,
        event: PhoneConnectionEvent.Reconnected,
    ): ConnectUiState {
        val swap = { current: SourcePhone ->
            current.withReconnected(previousId = event.previousId, phone = event.phone)
        }

        return when (state) {
            is ConnectUiState.Choose -> {
                state.copy(
                    phones = state.phones.map(swap).toPersistentList(),
                    selected = swap(state.selected),
                )
            }

            is ConnectUiState.Permission -> state.copy(phone = swap(state.phone))

            is ConnectUiState.Declined -> {
                state.copy(request = state.request.copy(phone = swap(state.request.phone)))
            }

            is ConnectUiState.AccessAgain -> {
                state.copy(request = state.request.copy(phone = swap(state.request.phone)))
            }

            is ConnectUiState.Switching -> {
                state.withPhoneBack(
                    phone = state.request.phone,
                    next = state.request.next,
                    event = event,
                )
            }

            is ConnectUiState.Confirm -> {
                state.withPhoneBack(
                    phone = state.phone,
                    next = TransferStage.Confirm,
                    event = event,
                )
            }

            is ConnectUiState.Reading -> {
                state.withPhoneBack(
                    phone = state.phone,
                    next = TransferStage.Reading,
                    event = event,
                )
            }

            ConnectUiState.Searching,
            ConnectUiState.NotFound,
            -> state
        }
    }
}

internal fun SourcePhone.withReconnected(previousId: PhoneId, phone: SourcePhone): SourcePhone {
    return when (id) {
        previousId -> phone
        else -> this
    }
}

private fun ConnectUiState.Permission.withResult(id: PhoneId, granted: Boolean): ConnectUiState {
    return when {
        phone.id != id -> this
        !granted -> ConnectUiState.Declined(request = this)
        next == TransferStage.Confirm -> ConnectUiState.Confirm(phone = phone)
        else -> ConnectUiState.Reading(phone = phone)
    }
}

private fun ConnectUiState.Permission.withSwitchStarted(id: PhoneId): ConnectUiState {
    return when (phone.id) {
        id -> ConnectUiState.Switching(request = this)
        else -> this
    }
}

private fun ConnectUiState.Confirm.withPhoneAccepted(id: PhoneId): ConnectUiState {
    return when (phone.id) {
        id -> ConnectUiState.Reading(phone = phone)
        else -> this
    }
}

private fun ConnectUiState.withPhoneBack(
    phone: SourcePhone,
    next: TransferStage,
    event: PhoneConnectionEvent.Reconnected,
): ConnectUiState {
    val request = ConnectUiState.Permission(phone = event.phone, next = next)

    return when {
        phone.id != event.previousId -> this
        event.hasAccess -> request.withResult(id = event.phone.id, granted = true)
        else -> ConnectUiState.AccessAgain(request = request)
    }
}
