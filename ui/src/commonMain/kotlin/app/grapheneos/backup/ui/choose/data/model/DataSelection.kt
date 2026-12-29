package app.grapheneos.backup.ui.choose.data.model

import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.source.d2d.data.model.FolderPath
import app.grapheneos.backup.source.d2d.data.model.SettingsGroup

internal data class DataSelection(
    val checkedCategories: Set<DataCategory> = DataCategory.entries.toSet(),
    val messages: MessagesSelection = MessagesSelection(),
    val photos: ItemSelection<FolderPath?> = ItemSelection.Everything,
    val files: ItemSelection<FolderPath?> = ItemSelection.Everything,
    val settings: ItemSelection<SettingsGroup> = ItemSelection.Everything,
)

// A switched-off category copies nothing, but keeps its selection for when it is switched on again.
// Attachments keep their value here too, as they do while only SMS is off.
internal fun DataSelection.messagesToCopy(): MessagesSelection {
    return when (DataCategory.MESSAGES_CALLS) {
        in checkedCategories -> messages
        else -> messages.copy(sms = false, calls = false)
    }
}

internal fun DataSelection.foldersToCopy(category: FolderCategory): ItemSelection<FolderPath?> {
    return when (category.dataCategory) {
        in checkedCategories -> folders(category = category)
        else -> ItemSelection.Only(items = emptySet())
    }
}

internal fun DataSelection.settingsToCopy(): ItemSelection<SettingsGroup> {
    return when (DataCategory.SETTINGS) {
        in checkedCategories -> settings
        else -> ItemSelection.Only(items = emptySet())
    }
}

internal fun DataSelection.withCategory(category: DataCategory, checked: Boolean): DataSelection {
    val categories = when {
        checked -> checkedCategories + category
        else -> checkedCategories - category
    }

    return copy(checkedCategories = categories)
}

// Switches the category on, or off when folders is empty.
internal fun DataSelection.withFolders(
    category: FolderCategory,
    folders: ItemSelection<FolderPath?>,
): DataSelection {
    val switched = withCategory(category = category.dataCategory, checked = !folders.isEmpty())

    return when (category) {
        FolderCategory.PHOTOS -> switched.copy(photos = folders)
        FolderCategory.FILES -> switched.copy(files = folders)
    }
}

// Switches the category on, or off when settings is empty.
internal fun DataSelection.withSettings(settings: ItemSelection<SettingsGroup>): DataSelection {
    return withCategory(category = DataCategory.SETTINGS, checked = !settings.isEmpty())
        .copy(settings = settings)
}

internal fun DataSelection.withEmptySelectionsReset(): DataSelection {
    return DataCategory.entries.fold(initial = this) { selection, category ->
        selection.withSelectionResetIfEmpty(category = category)
    }
}

internal fun DataSelection.withSelectionResetIfEmpty(category: DataCategory): DataSelection {
    return when (category) {
        DataCategory.MESSAGES_CALLS -> copy(messages = messages.orEverything())
        DataCategory.PHOTOS -> copy(photos = photos.orEverything())
        DataCategory.FILES -> copy(files = files.orEverything())
        DataCategory.SETTINGS -> copy(settings = settings.orEverything())

        // Nothing inside these categories can be chosen yet.
        DataCategory.CONTACTS,
        DataCategory.APPS,
        -> this
    }
}

private fun DataSelection.folders(category: FolderCategory): ItemSelection<FolderPath?> {
    return when (category) {
        FolderCategory.PHOTOS -> photos
        FolderCategory.FILES -> files
    }
}
