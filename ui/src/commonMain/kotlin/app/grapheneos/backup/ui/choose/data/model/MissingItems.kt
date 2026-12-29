package app.grapheneos.backup.ui.choose.data.model

import app.grapheneos.backup.source.d2d.data.model.CategoryInventory
import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.source.d2d.data.model.Folder
import app.grapheneos.backup.source.d2d.data.model.FolderPath

internal fun DataSelection.withoutMissingItems(inventory: CategoryInventory): DataSelection {
    return when (inventory) {
        is CategoryInventory.Photos -> {
            val remaining = photos.withoutMissing(availableItems = inventory.folders.paths())

            copy(photos = remaining)
                .switchedOffIfEmpty(category = inventory.category, selection = remaining)
        }

        is CategoryInventory.Files -> {
            val remaining = files.withoutMissing(availableItems = inventory.folders.paths())

            copy(files = remaining)
                .switchedOffIfEmpty(category = inventory.category, selection = remaining)
        }

        is CategoryInventory.Settings -> {
            val remaining = settings.withoutMissing(availableItems = inventory.groupBytes.keys)

            copy(settings = remaining)
                .switchedOffIfEmpty(category = inventory.category, selection = remaining)
        }

        is CategoryInventory.Contacts,
        is CategoryInventory.MessagesCalls,
        is CategoryInventory.Apps,
        -> this
    }
}

private fun List<Folder>.paths(): Set<FolderPath?> {
    return map(Folder::path).toSet()
}

private fun DataSelection.switchedOffIfEmpty(
    category: DataCategory,
    selection: ItemSelection<*>,
): DataSelection {
    return when {
        selection.isEmpty() -> withCategory(category = category, checked = false)
        else -> this
    }
}
