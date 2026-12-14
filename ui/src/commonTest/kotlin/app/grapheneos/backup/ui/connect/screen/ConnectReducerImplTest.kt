package app.grapheneos.backup.ui.connect.screen

import app.grapheneos.backup.source.d2d.data.model.PhoneConnectionEvent
import app.grapheneos.backup.ui.connect.screen.model.ConnectUiState
import app.grapheneos.backup.ui.connect.screen.model.TransferStage
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf

internal class ConnectReducerImplTest {
    private val reducer = ConnectReducerImpl()

    private val choice = ConnectUiState.Choose(
        phones = persistentListOf(firstPhone, secondPhone),
        selected = firstPhone,
    )

    @Test
    fun onPhoneClick_listedPhone_selectsIt() {
        val state = reducer.onPhoneClick(state = choice, phone = secondPhone)

        assertEquals(expected = choice.copy(selected = secondPhone), actual = state)
    }

    @Test
    fun onPhoneClick_unlistedPhone_keepsSelection() {
        val state = reducer.onPhoneClick(state = choice, phone = thirdPhone)

        assertEquals(expected = choice, actual = state)
    }

    @Test
    fun onPhoneClick_noChoice_keepsState() {
        val state = reducer.onPhoneClick(state = ConnectUiState.Searching, phone = firstPhone)

        assertEquals(expected = ConnectUiState.Searching, actual = state)
    }

    @Test
    fun toChoice_declinedPhoneListed_selectsDeclinedPhone() {
        val state = reducer.toChoice(
            state = ConnectUiState.Declined(request = secondPhoneConfirmRequest),
            phones = listOf(firstPhone, secondPhone),
        )

        assertEquals(expected = choice.copy(selected = secondPhone), actual = state)
    }

    @Test
    fun toChoice_selectedPhoneGone_selectsFirstPhone() {
        val state = reducer.toChoice(
            state = choice.copy(selected = secondPhone),
            phones = listOf(firstPhone, thirdPhone),
        )

        assertEquals(
            expected = ConnectUiState.Choose(
                phones = persistentListOf(firstPhone, thirdPhone),
                selected = firstPhone,
            ),
            actual = state,
        )
    }

    @Test
    fun toChoice_noPreviousPhone_selectsFirstPhone() {
        val state = reducer.toChoice(
            state = ConnectUiState.Searching,
            phones = listOf(firstPhone, secondPhone),
        )

        assertEquals(expected = choice, actual = state)
    }

    @Test
    fun toPermission_confirmedPhone_goesOnReading() {
        val request = reducer.toPermission(phone = firstPhone, confirmedPhoneId = firstPhone.id)

        assertEquals(
            expected = ConnectUiState.Permission(phone = firstPhone, next = TransferStage.Reading),
            actual = request,
        )
    }

    @Test
    fun toPermission_otherPhoneConfirmed_asksToConfirm() {
        val request = reducer.toPermission(phone = secondPhone, confirmedPhoneId = firstPhone.id)

        assertEquals(
            expected = ConnectUiState.Permission(phone = secondPhone, next = TransferStage.Confirm),
            actual = request,
        )
    }

    @Test
    fun toPermission_noPhoneConfirmed_asksToConfirm() {
        val request = reducer.toPermission(phone = firstPhone, confirmedPhoneId = null)

        assertEquals(
            expected = ConnectUiState.Permission(phone = firstPhone, next = TransferStage.Confirm),
            actual = request,
        )
    }

    @Test
    fun onPermissionResult_grantedForConfirm_confirms() {
        val state = reducer.onPermissionResult(
            state = firstPhoneConfirmRequest,
            event = PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = true),
        )

        assertEquals(expected = ConnectUiState.Confirm(phone = firstPhone), actual = state)
    }

    @Test
    fun onPermissionResult_grantedForReading_reads() {
        val state = reducer.onPermissionResult(
            state = secondPhoneReadRequest,
            event = PhoneConnectionEvent.PermissionResult(id = secondPhone.id, granted = true),
        )

        assertEquals(expected = ConnectUiState.Reading(phone = secondPhone), actual = state)
    }

    @Test
    fun onPermissionResult_denied_declines() {
        val state = reducer.onPermissionResult(
            state = firstPhoneConfirmRequest,
            event = PhoneConnectionEvent.PermissionResult(id = firstPhone.id, granted = false),
        )

        assertEquals(
            expected = ConnectUiState.Declined(request = firstPhoneConfirmRequest),
            actual = state,
        )
    }

    @Test
    fun onPermissionResult_otherPhone_keepsRequest() {
        val state = reducer.onPermissionResult(
            state = firstPhoneConfirmRequest,
            event = PhoneConnectionEvent.PermissionResult(id = secondPhone.id, granted = true),
        )

        assertEquals(expected = firstPhoneConfirmRequest, actual = state)
    }

    @Test
    fun onPhoneAccepted_confirmingPhone_reads() {
        val state = reducer.onPhoneAccepted(
            state = ConnectUiState.Confirm(phone = firstPhone),
            event = PhoneConnectionEvent.PhoneAccepted(id = firstPhone.id),
        )

        assertEquals(expected = ConnectUiState.Reading(phone = firstPhone), actual = state)
    }

    @Test
    fun onPhoneAccepted_otherPhone_keepsConfirm() {
        val confirm = ConnectUiState.Confirm(phone = firstPhone)

        val state = reducer.onPhoneAccepted(
            state = confirm,
            event = PhoneConnectionEvent.PhoneAccepted(id = secondPhone.id),
        )

        assertEquals(expected = confirm, actual = state)
    }

    @Test
    fun onPhoneAccepted_reading_keepsReading() {
        val reading = ConnectUiState.Reading(phone = firstPhone)

        val state = reducer.onPhoneAccepted(
            state = reading,
            event = PhoneConnectionEvent.PhoneAccepted(id = firstPhone.id),
        )

        assertEquals(expected = reading, actual = state)
    }

    @Test
    fun onReconnected_declined_replacesPhone() {
        val state = reducer.onReconnected(
            state = ConnectUiState.Declined(request = firstPhoneConfirmRequest),
            event = reconnectedAsSecondPhone,
        )

        assertEquals(
            expected = ConnectUiState.Declined(request = secondPhoneConfirmRequest),
            actual = state,
        )
    }

    @Test
    fun onReconnected_accessAgain_replacesPhone() {
        val state = reducer.onReconnected(
            state = ConnectUiState.AccessAgain(request = firstPhoneConfirmRequest),
            event = reconnectedAsSecondPhone,
        )

        assertEquals(
            expected = ConnectUiState.AccessAgain(request = secondPhoneConfirmRequest),
            actual = state,
        )
    }

    @Test
    fun onReconnected_confirming_asksAccessAgainToConfirm() {
        val state = reducer.onReconnected(
            state = ConnectUiState.Confirm(phone = firstPhone),
            event = reconnectedAsSecondPhone,
        )

        assertEquals(
            expected = ConnectUiState.AccessAgain(request = secondPhoneConfirmRequest),
            actual = state,
        )
    }

    @Test
    fun onReconnected_reading_asksAccessAgainToRead() {
        val state = reducer.onReconnected(
            state = ConnectUiState.Reading(phone = firstPhone),
            event = reconnectedAsSecondPhone,
        )

        assertEquals(
            expected = ConnectUiState.AccessAgain(request = secondPhoneReadRequest),
            actual = state,
        )
    }

    @Test
    fun onReconnected_otherPhoneReading_keepsReading() {
        val reading = ConnectUiState.Reading(phone = thirdPhone)

        val state = reducer.onReconnected(state = reading, event = reconnectedAsSecondPhone)

        assertEquals(expected = reading, actual = state)
    }

    @Test
    fun onReconnected_choice_replacesListedPhone() {
        val state = reducer.onReconnected(state = choice, event = reconnectedAsThirdPhone)

        assertEquals(
            expected = ConnectUiState.Choose(
                phones = persistentListOf(firstPhone, thirdPhone),
                selected = firstPhone,
            ),
            actual = state,
        )
    }

    @Test
    fun onReconnected_request_replacesPhone() {
        val state = reducer.onReconnected(
            state = firstPhoneConfirmRequest,
            event = reconnectedAsSecondPhone,
        )

        assertEquals(expected = secondPhoneConfirmRequest, actual = state)
    }

    @Test
    fun onReconnected_searching_keepsSearching() {
        val state = reducer.onReconnected(
            state = ConnectUiState.Searching,
            event = reconnectedAsSecondPhone,
        )

        assertEquals(expected = ConnectUiState.Searching, actual = state)
    }
}
