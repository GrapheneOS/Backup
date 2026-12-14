package app.grapheneos.backup.source.d2d.data

import app.grapheneos.backup.source.d2d.data.model.PhoneConnectionEvent
import app.grapheneos.backup.source.d2d.data.model.PhoneId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

/** Sends nothing until the app can talk to another phone, so every search times out. */
public class PhoneConnectionSourceImpl : PhoneConnectionSource {
    override fun observeEvents(): Flow<PhoneConnectionEvent> {
        return emptyFlow()
    }

    override fun requestPermission(phoneId: PhoneId) {
        // No phone is found yet, so there is nothing to ask for.
    }
}
