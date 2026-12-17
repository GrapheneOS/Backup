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
        val packageBytes: Map<String, Long>,
        val withDataPackages: Set<String>,
    ) : CategoryInventory {
        override val category: DataCategory = DataCategory.APPS
        override val sizeBytes: Long = packageBytes.values.sum()
    }

    public data class Photos(
        val folders: List<Folder>,
    ) : CategoryInventory {
        override val category: DataCategory = DataCategory.PHOTOS
        override val sizeBytes: Long = folders.sumOf(Folder::sizeBytes)
    }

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
