package app.grapheneos.backup.ui.choose.data

import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.ui.choose.data.model.DataSelection
import app.grapheneos.backup.ui.choose.data.model.MessagesPart
import app.grapheneos.backup.ui.choose.data.model.messagesToCopy
import app.grapheneos.backup.ui.choose.data.model.orEverything
import app.grapheneos.backup.ui.choose.data.model.withCategory
import app.grapheneos.backup.ui.choose.data.model.withPart
import app.grapheneos.backup.ui.navigation.ConnectionId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

internal interface SelectionRepository {
    fun observeSelection(connectionId: ConnectionId): Flow<DataSelection>

    fun setCategoryChecked(connectionId: ConnectionId, category: DataCategory, checked: Boolean)

    // Switches the category on, or off once nothing in it is left. Switching SMS or calls on in a
    // switched-off category selects only that one, and attachments keep their value.
    fun setMessagesPartChecked(connectionId: ConnectionId, part: MessagesPart, checked: Boolean)

    fun clearSelection(connectionId: ConnectionId)
}

internal class SelectionRepositoryImpl : SelectionRepository {
    private val selections = MutableStateFlow<Map<ConnectionId, DataSelection>>(value = emptyMap())

    override fun observeSelection(connectionId: ConnectionId): Flow<DataSelection> {
        return selections
            .map { current -> current.selectionOf(connectionId = connectionId) }
            .distinctUntilChanged()
    }

    override fun setCategoryChecked(
        connectionId: ConnectionId,
        category: DataCategory,
        checked: Boolean,
    ) {
        updateSelection(connectionId = connectionId) { current ->
            val switchesMessagesOn = checked && category == DataCategory.MESSAGES_CALLS
            val messages = when {
                switchesMessagesOn -> current.messages.orEverything()
                else -> current.messages
            }

            current
                .withCategory(category = category, checked = checked)
                .copy(messages = messages)
        }
    }

    override fun setMessagesPartChecked(
        connectionId: ConnectionId,
        part: MessagesPart,
        checked: Boolean,
    ) {
        updateSelection(connectionId = connectionId) { current ->
            val messages = current.messagesToCopy().withPart(part = part, checked = checked)

            current
                .withCategory(
                    category = DataCategory.MESSAGES_CALLS,
                    checked = !messages.isEmpty(),
                )
                .copy(messages = messages)
        }
    }

    override fun clearSelection(connectionId: ConnectionId) {
        selections.update { current -> current - connectionId }
    }

    private fun updateSelection(
        connectionId: ConnectionId,
        change: (DataSelection) -> DataSelection,
    ) {
        selections.update { current ->
            val selection = change(current.selectionOf(connectionId = connectionId))

            current + (connectionId to selection)
        }
    }
}

private fun Map<ConnectionId, DataSelection>.selectionOf(
    connectionId: ConnectionId,
): DataSelection {
    return get(connectionId) ?: DataSelection()
}
