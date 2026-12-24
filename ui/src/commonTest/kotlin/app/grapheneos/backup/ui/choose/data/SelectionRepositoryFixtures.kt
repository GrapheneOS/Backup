package app.grapheneos.backup.ui.choose.data

import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.source.d2d.data.model.SettingsGroup
import app.grapheneos.backup.ui.choose.data.model.DataSelection
import app.grapheneos.backup.ui.choose.data.model.ItemSelection
import app.grapheneos.backup.ui.choose.data.model.MessagesPart
import app.grapheneos.backup.ui.navigation.ConnectionId
import kotlinx.coroutines.channels.Channel

internal val sampleConnectionId = ConnectionId(value = "connection")

internal val everyCategoryButMessages = DataCategory.entries.toSet() - DataCategory.MESSAGES_CALLS

internal val everyCategoryButSettings = DataCategory.entries.toSet() - DataCategory.SETTINGS

internal val onlyTextSize = ItemSelection.Only(items = setOf(SettingsGroup.TEXT_SIZE))

internal fun selectionUpdates(): Channel<DataSelection> {
    return Channel(capacity = Channel.UNLIMITED)
}

internal fun SelectionRepository.uncheckEveryMessagesPart() {
    MessagesPart.entries.forEach { part ->
        setMessagesPartChecked(connectionId = sampleConnectionId, part = part, checked = false)
    }
}
