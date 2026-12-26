package app.grapheneos.backup.source.d2d.data

import app.grapheneos.backup.source.d2d.data.model.CategoryInventory
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

// Counts nothing until the USB link can ask the other phone, so every category stays counting.
public class InventorySourceImpl : InventorySource {
    override fun observeInventory(): Flow<List<CategoryInventory>> {
        return flow {
            emit(emptyList())
            awaitCancellation()
        }
    }
}
