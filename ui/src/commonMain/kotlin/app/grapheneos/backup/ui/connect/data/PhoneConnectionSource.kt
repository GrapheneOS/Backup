package app.grapheneos.backup.ui.connect.data

import app.grapheneos.backup.ui.connect.data.model.PhoneConnectionEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

internal interface PhoneConnectionSource {
    /**
     * Starts with a [PhoneConnectionEvent.Discovery] of the phones already on the cable, if there
     * are any, and sends a new one whenever they change. An empty one means the last phone left.
     */
    fun observeEvents(): Flow<PhoneConnectionEvent>

    /** The system asks the user; the answer arrives as [PhoneConnectionEvent.PermissionResult]. */
    fun requestPermission(phoneId: String)
}

/** Sends nothing until the app can talk to another phone, so every search times out. */
internal class PhoneConnectionSourceImpl : PhoneConnectionSource {
    override fun observeEvents(): Flow<PhoneConnectionEvent> {
        return emptyFlow()
    }

    override fun requestPermission(phoneId: String) {
        // No phone is found yet, so there is nothing to ask for.
    }
}
