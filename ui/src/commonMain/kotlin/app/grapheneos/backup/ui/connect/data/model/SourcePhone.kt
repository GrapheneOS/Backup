package app.grapheneos.backup.ui.connect.data.model

import androidx.compose.runtime.Immutable

@Immutable
internal data class SourcePhone(
    val id: String,
    val name: String,
    val detail: String = "",
)
