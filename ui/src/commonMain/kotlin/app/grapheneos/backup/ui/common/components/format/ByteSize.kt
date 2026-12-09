package app.grapheneos.backup.ui.common.components.format

import androidx.compose.runtime.Immutable

@Immutable
internal data class ByteSize(
    val amount: String,
    val unit: ByteUnit,
)
