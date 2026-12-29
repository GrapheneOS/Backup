package app.grapheneos.backup.ui.choose.data

import app.grapheneos.backup.source.d2d.data.model.AppInventory
import app.grapheneos.backup.source.d2d.data.model.CategoryInventory
import app.grapheneos.backup.source.d2d.data.model.Folder
import app.grapheneos.backup.source.d2d.data.model.FolderPath
import app.grapheneos.backup.source.d2d.data.model.PackageName
import app.grapheneos.backup.source.d2d.data.model.SettingsGroup
import kotlinx.coroutines.channels.Channel

internal val contactsInventory = CategoryInventory.Contacts(
    count = 312,
    accounts = listOf("Google", "phone"),
    sizeBytes = 1_000,
)

internal val messagesInventory = CategoryInventory.MessagesCalls(
    smsCount = 4_812,
    callCount = 1_240,
    smsBytes = 400,
    attachmentBytes = 1_000,
    callBytes = 600,
)

internal val appsInventory = CategoryInventory.Apps(
    apps = listOf(
        AppInventory(
            packageName = PackageName(value = "org.example.bank"),
            sizeBytes = 2_000,
            hasData = true,
        ),
        AppInventory(
            packageName = PackageName(value = "org.example.maps"),
            sizeBytes = 800,
            hasData = true,
        ),
        AppInventory(
            packageName = PackageName(value = "org.example.weather"),
            sizeBytes = 200,
            hasData = false,
        ),
    ),
)

internal val cameraPath = FolderPath(value = "DCIM/Camera")

internal val screenshotsPath = FolderPath(value = "Pictures/Screenshots")

internal val photosInventory = CategoryInventory.Photos(
    folders = listOf(
        Folder(
            path = cameraPath,
            itemCount = 6_412,
            sizeBytes = 3_000,
        ),
        Folder(
            path = screenshotsPath,
            itemCount = 2_000,
            sizeBytes = 1_000,
        ),
    ),
)

internal val onlyCameraInventory = CategoryInventory.Photos(
    folders = photosInventory.folders.filter { folder -> folder.path == cameraPath },
)

internal val filesInventory = CategoryInventory.Files(
    folders = listOf(
        Folder(
            path = null,
            itemCount = 3,
            sizeBytes = 500,
        ),
        Folder(
            path = FolderPath(value = "Documents"),
            itemCount = 12,
            sizeBytes = 1_500,
        ),
        Folder(
            path = FolderPath(value = "Download"),
            itemCount = 40,
            sizeBytes = 3_000,
        ),
    ),
)

internal val settingsInventory = CategoryInventory.Settings(
    groupBytes = mapOf(
        SettingsGroup.APPEARANCE to 600L,
        SettingsGroup.TEXT_SIZE to 400L,
    ),
)

internal val fullInventory = listOf(
    contactsInventory,
    messagesInventory,
    appsInventory,
    photosInventory,
    filesInventory,
    settingsInventory,
)

internal val FULL_INVENTORY_BYTES = fullInventory.sumOf(CategoryInventory::sizeBytes)

internal fun inventoryUpdates(): Channel<List<CategoryInventory>> {
    return Channel(capacity = Channel.UNLIMITED)
}
