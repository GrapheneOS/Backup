package app.grapheneos.backup.ui.choose.category.screen

import app.grapheneos.backup.source.d2d.data.model.CategoryInventory
import app.grapheneos.backup.source.d2d.data.model.InventoryReadException
import app.grapheneos.backup.source.d2d.data.model.PhoneDisconnectedException
import app.grapheneos.backup.ui.choose.category.screen.model.CategoryEffect
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch

internal fun Flow<List<CategoryInventory>>.catchInventoryFailure(
    onFailure: suspend (CategoryEffect) -> Unit,
): Flow<List<CategoryInventory>> {
    return catch { cause ->
        when (cause) {
            is InventoryReadException -> onFailure(CategoryEffect.InventoryFailed)
            is PhoneDisconnectedException -> onFailure(CategoryEffect.PhoneDisconnected)
            else -> throw cause
        }
    }
}
