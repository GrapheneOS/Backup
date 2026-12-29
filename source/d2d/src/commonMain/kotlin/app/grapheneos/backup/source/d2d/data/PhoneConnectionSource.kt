package app.grapheneos.backup.source.d2d.data

import app.grapheneos.backup.source.d2d.data.model.PhoneConnectionEvent
import app.grapheneos.backup.source.d2d.data.model.PhoneId
import kotlinx.coroutines.flow.Flow

public interface PhoneConnectionSource {
    /**
     * Starts with a [PhoneConnectionEvent.Discovery] of the phones already on the cable, if there
     * are any, and sends a new one whenever they change. An empty one means that there is no phone
     * to copy from: none is on the cable, or none of them could switch its USB mode. While a phone
     * switches its USB mode, changes to the others wait until it is done.
     */
    public fun observeEvents(): Flow<PhoneConnectionEvent>

    /**
     * The system asks the user; the answer arrives as [PhoneConnectionEvent.PermissionResult] at the
     * newest collector of [observeEvents], or as [PhoneConnectionEvent.SwitchStarted] when the user
     * allows access to a phone that isn't in the right USB mode yet. No answer comes when the phone
     * leaves the cable or another request follows first, or when the system drops its prompt, as it
     * can when the user goes to another app instead of answering.
     */
    public fun requestPermission(phoneId: PhoneId)

    /**
     * Sends every collector of [observeEvents] a [PhoneConnectionEvent.Discovery] of all the phones
     * on the cable, even if none of them changed. It also lists those that couldn't switch their USB
     * mode, for another try.
     */
    public fun searchAgain()
}
