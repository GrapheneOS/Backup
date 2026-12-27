package app.grapheneos.backup.source.d2d.data

import app.grapheneos.backup.source.d2d.data.model.PhoneConnectionEvent
import app.grapheneos.backup.source.d2d.data.model.PhoneId
import kotlinx.coroutines.flow.Flow

public interface PhoneConnectionSource {
    /**
     * Starts with a [PhoneConnectionEvent.Discovery] of the phones already on the cable, if there
     * are any, and sends a new one whenever they change. An empty one means the last phone left.
     */
    public fun observeEvents(): Flow<PhoneConnectionEvent>

    /**
     * The system asks the user; the answer arrives as [PhoneConnectionEvent.PermissionResult] at the
     * newest collector of [observeEvents]. No answer comes when the phone leaves the cable or another
     * request follows first, or when the system drops its prompt, as it can when the user goes to
     * another app instead of answering.
     */
    public fun requestPermission(phoneId: PhoneId)
}
