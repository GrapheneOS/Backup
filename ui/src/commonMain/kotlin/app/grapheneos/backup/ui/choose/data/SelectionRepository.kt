package app.grapheneos.backup.ui.choose.data

import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.ui.choose.data.model.DataSelection
import app.grapheneos.backup.ui.choose.data.model.MessagesPart
import app.grapheneos.backup.ui.choose.data.model.messagesToCopy
import app.grapheneos.backup.ui.choose.data.model.orEverything
import app.grapheneos.backup.ui.choose.data.model.withCategory
import app.grapheneos.backup.ui.choose.data.model.withPart
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal interface SelectionRepository {
    fun observeSelection(): Flow<DataSelection>

    fun setCategoryChecked(category: DataCategory, checked: Boolean)

    // Switches the category on, or off once nothing in it is left. Switching SMS or calls on in a
    // switched-off category selects only that one, and attachments keep their value.
    fun setMessagesPartChecked(part: MessagesPart, checked: Boolean)
}

internal class SelectionRepositoryImpl : SelectionRepository {
    private val selection = MutableStateFlow(DataSelection())

    override fun observeSelection(): Flow<DataSelection> {
        return selection.asStateFlow()
    }

    override fun setCategoryChecked(category: DataCategory, checked: Boolean) {
        selection.update { current ->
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

    override fun setMessagesPartChecked(part: MessagesPart, checked: Boolean) {
        selection.update { current ->
            val messages = current.messagesToCopy().withPart(part = part, checked = checked)

            current
                .withCategory(
                    category = DataCategory.MESSAGES_CALLS,
                    checked = !messages.isEmpty(),
                )
                .copy(messages = messages)
        }
    }
}
