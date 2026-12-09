package app.grapheneos.backup.ui.choose.screen.model

import androidx.compose.runtime.Immutable
import app.grapheneos.backup.source.d2d.data.model.DataCategory

@Immutable
internal data class CategoryUiModel(
    val category: DataCategory,
    val checked: Boolean,
    val summary: CategorySummary? = null,
)
