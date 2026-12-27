package app.grapheneos.backup.ui.choose.screen.model

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList

@Immutable
internal sealed interface CategorySummary {
    val sizeBytes: Long

    @Immutable
    data class Contacts(
        val count: Int,
        val accounts: ImmutableList<String>,
        override val sizeBytes: Long,
    ) : CategorySummary

    @Immutable
    data class MessagesCalls(
        val smsCount: Int,
        val callCount: Int,
        val included: MessagesCallsIncluded,
        override val sizeBytes: Long,
    ) : CategorySummary

    @Immutable
    data class Apps(
        val count: Int,
        val withDataCount: Int,
        override val sizeBytes: Long,
    ) : CategorySummary

    @Immutable
    data class Photos(
        val count: Int,
        override val sizeBytes: Long,
    ) : CategorySummary

    @Immutable
    data class Files(
        override val sizeBytes: Long,
    ) : CategorySummary

    /** Photos or files with only some of their folders selected. */
    @Immutable
    data class SomeFolders(
        val folderCount: Int,
        val selectedFolderCount: Int,
        override val sizeBytes: Long,
    ) : CategorySummary

    @Immutable
    data class Settings(
        val groupCount: Int,
        val selectedGroupCount: Int,
        override val sizeBytes: Long,
    ) : CategorySummary
}
