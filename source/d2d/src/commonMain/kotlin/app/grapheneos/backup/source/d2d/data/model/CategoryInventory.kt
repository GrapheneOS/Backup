package app.grapheneos.backup.source.d2d.data.model

public sealed interface CategoryInventory {
    public val category: DataCategory
    public val sizeBytes: Long

    public data class Contacts(
        val count: Int,
        val accounts: List<String>,
        override val sizeBytes: Long,
    ) : CategoryInventory {
        override val category: DataCategory = DataCategory.CONTACTS
    }

    public data class MessagesCalls(
        val smsCount: Int,
        val callCount: Int,
        val smsBytes: Long,
        val attachmentBytes: Long,
        val callBytes: Long,
    ) : CategoryInventory {
        override val category: DataCategory = DataCategory.MESSAGES_CALLS
        override val sizeBytes: Long = smsBytes + attachmentBytes + callBytes
    }

    public data class Apps(
        val apps: List<AppInventory>,
    ) : CategoryInventory {
        override val category: DataCategory = DataCategory.APPS
        override val sizeBytes: Long = apps.sumOf(AppInventory::sizeBytes)
    }

    /** Lists the folders that hold images and videos by their full path, such as "DCIM/Camera". */
    public data class Photos(
        val folders: List<Folder>,
    ) : CategoryInventory {
        override val category: DataCategory = DataCategory.PHOTOS
        override val sizeBytes: Long = folders.sumOf(Folder::sizeBytes)
    }

    /**
     * Lists the files that are not images or videos by their top-level folder, so
     * "Download/Books/novel.pdf" counts towards "Download".
     */
    public data class Files(
        val folders: List<Folder>,
    ) : CategoryInventory {
        override val category: DataCategory = DataCategory.FILES
        override val sizeBytes: Long = folders.sumOf(Folder::sizeBytes)
    }

    public data class Settings(
        val groupBytes: Map<SettingsGroup, Long>,
    ) : CategoryInventory {
        override val category: DataCategory = DataCategory.SETTINGS
        override val sizeBytes: Long = groupBytes.values.sum()
    }
}
