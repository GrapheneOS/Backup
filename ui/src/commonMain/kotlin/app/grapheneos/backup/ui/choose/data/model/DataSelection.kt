package app.grapheneos.backup.ui.choose.data.model

import app.grapheneos.backup.source.d2d.data.model.DataCategory

internal data class DataSelection(
    val checkedCategories: Set<DataCategory> = DataCategory.entries.toSet(),
    val messages: MessagesSelection = MessagesSelection(),
)

// A switched-off category copies nothing, but keeps its selection for when it is switched on again.
// Attachments keep their value here too, as they do while only SMS is off.
internal fun DataSelection.messagesToCopy(): MessagesSelection {
    return when (DataCategory.MESSAGES_CALLS) {
        in checkedCategories -> messages
        else -> messages.copy(sms = false, calls = false)
    }
}

internal fun DataSelection.withCategory(category: DataCategory, checked: Boolean): DataSelection {
    val categories = when {
        checked -> checkedCategories + category
        else -> checkedCategories - category
    }

    return copy(checkedCategories = categories)
}
