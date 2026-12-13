package app.grapheneos.backup.ui.choose.data.model

internal data class MessagesSelection(
    val sms: Boolean = true,
    val attachments: Boolean = true,
    val calls: Boolean = true,
) {
    // Attachments keep their own value while SMS is off.
    fun includesAttachments(): Boolean {
        return sms && attachments
    }

    // Attachments are copied only with SMS, so checking them alone leaves the selection empty.
    fun isEmpty(): Boolean {
        return !sms && !calls
    }
}

internal fun MessagesSelection.orEverything(): MessagesSelection {
    return when {
        isEmpty() -> MessagesSelection()
        else -> this
    }
}

internal fun MessagesSelection.withPart(part: MessagesPart, checked: Boolean): MessagesSelection {
    return when (part) {
        MessagesPart.SMS -> copy(sms = checked)
        MessagesPart.ATTACHMENTS -> copy(attachments = checked)
        MessagesPart.CALLS -> copy(calls = checked)
    }
}
