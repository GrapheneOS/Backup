package app.grapheneos.backup.ui.choose.messages.screen.model

import androidx.compose.runtime.Immutable

/** @property counts Null while the other phone is still counting its messages and calls. */
@Immutable
internal data class MessagesCallsUiState(
    val smsChecked: Boolean,
    val attachmentsChecked: Boolean,
    val callsChecked: Boolean,
    val counts: MessagesCallsCounts?,
)
