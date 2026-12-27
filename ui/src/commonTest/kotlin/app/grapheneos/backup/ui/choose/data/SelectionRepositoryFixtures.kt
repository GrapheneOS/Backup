package app.grapheneos.backup.ui.choose.data

import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.source.d2d.data.model.FolderPath
import app.grapheneos.backup.source.d2d.data.model.SettingsGroup
import app.grapheneos.backup.ui.choose.data.model.DataSelection
import app.grapheneos.backup.ui.choose.data.model.FolderCategory
import app.grapheneos.backup.ui.choose.data.model.ItemSelection
import app.grapheneos.backup.ui.choose.data.model.MessagesPart
import app.grapheneos.backup.ui.navigation.ConnectionId
import kotlinx.coroutines.channels.Channel

internal val sampleConnectionId = ConnectionId(value = "connection")

internal val everyCategoryButMessages = DataCategory.entries.toSet() - DataCategory.MESSAGES_CALLS

internal val everyCategoryButPhotos = DataCategory.entries.toSet() - DataCategory.PHOTOS

internal val everyCategoryButSettings = DataCategory.entries.toSet() - DataCategory.SETTINGS

internal val onlyScreenshots = ItemSelection.Only<FolderPath?>(items = setOf(screenshotsPath))

internal val onlyTextSize = ItemSelection.Only(items = setOf(SettingsGroup.TEXT_SIZE))

internal fun selectionUpdates(): Channel<DataSelection> {
    return Channel(capacity = Channel.UNLIMITED)
}

internal fun SelectionRepository.setPhotosChecked(checked: Boolean) {
    setCategoryChecked(
        connectionId = sampleConnectionId,
        category = DataCategory.PHOTOS,
        checked = checked,
    )
}

internal fun SelectionRepository.selectOnlyScreenshots() {
    setFoldersChecked(
        connectionId = sampleConnectionId,
        category = FolderCategory.PHOTOS,
        paths = setOf(cameraPath),
        checked = false,
        allPaths = setOf(cameraPath, screenshotsPath),
    )
}

internal fun SelectionRepository.uncheckEveryMessagesPart() {
    MessagesPart.entries.forEach { part ->
        setMessagesPartChecked(connectionId = sampleConnectionId, part = part, checked = false)
    }
}
