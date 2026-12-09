package app.grapheneos.backup.source.d2d.data

import app.grapheneos.backup.source.d2d.data.model.CategoryInventory
import app.grapheneos.backup.source.d2d.data.model.PhoneDisconnectedException
import kotlinx.coroutines.flow.Flow

public interface InventorySource {
    /**
     * Lists every category counted so far; a missing one is still being counted.
     *
     * @throws PhoneDisconnectedException when no other phone is connected, as after the app restarts.
     */
    public fun observeInventory(): Flow<List<CategoryInventory>>
}
