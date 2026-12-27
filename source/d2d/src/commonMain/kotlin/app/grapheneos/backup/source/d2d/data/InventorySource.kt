package app.grapheneos.backup.source.d2d.data

import app.grapheneos.backup.source.d2d.data.model.CategoryInventory
import app.grapheneos.backup.source.d2d.data.model.FolderPath
import app.grapheneos.backup.source.d2d.data.model.InventoryReadException
import app.grapheneos.backup.source.d2d.data.model.PhoneDisconnectedException
import kotlinx.coroutines.flow.Flow

public interface InventorySource {
    /**
     * Lists every category counted so far; a missing one is still being counted.
     *
     * Two folders with the same path, such as "DCIM/Camera" in the phone's storage and on its SD
     * card, are listed as one folder with their counts and sizes added up. The files outside any
     * folder are added up the same way.
     *
     * The flow stays open after every category is counted. Collectors that overlap share one
     * reading of the other phone: one that starts while another is collecting, even after every
     * category is counted, gets the latest list at once instead of reading the phone again. A
     * failure reaches every collector, and collecting again after a failure starts a new reading.
     *
     * @throws PhoneDisconnectedException when no other phone is connected, as after the app restarts.
     * @throws InventoryReadException when the other phone is connected but its data can't be read, or
     *   it sent a folder path that [FolderPath] rejects.
     */
    public fun observeInventory(): Flow<List<CategoryInventory>>
}
