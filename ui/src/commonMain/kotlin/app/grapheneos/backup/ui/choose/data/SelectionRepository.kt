package app.grapheneos.backup.ui.choose.data

import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.ui.choose.data.model.DataSelection
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal interface SelectionRepository {
    fun observeSelection(): Flow<DataSelection>

    fun setCategoryChecked(category: DataCategory, checked: Boolean)
}

internal class SelectionRepositoryImpl : SelectionRepository {
    private val selection = MutableStateFlow(DataSelection())

    override fun observeSelection(): Flow<DataSelection> {
        return selection.asStateFlow()
    }

    override fun setCategoryChecked(category: DataCategory, checked: Boolean) {
        selection.update { current ->
            val categories = when {
                checked -> current.checkedCategories + category
                else -> current.checkedCategories - category
            }

            current.copy(checkedCategories = categories)
        }
    }
}
