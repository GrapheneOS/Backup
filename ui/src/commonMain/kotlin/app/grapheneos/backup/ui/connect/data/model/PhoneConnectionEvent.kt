package app.grapheneos.backup.ui.connect.data.model

internal sealed interface PhoneConnectionEvent {
    /** All the phones on the cable now, not only the new ones. */
    data class Discovery(
        val phones: List<SourcePhone>,
    ) : PhoneConnectionEvent

    /** The answer to the system prompt that `requestPermission` shows. */
    data class PermissionResult(
        val id: String,
        val granted: Boolean,
    ) : PhoneConnectionEvent

    /** The phone with [id] accepted the copy, so it starts listing its data. */
    data class PhoneAccepted(
        val id: String,
    ) : PhoneConnectionEvent

    /** The phone with [previousId] came back on the cable as [phone], with a new id. */
    data class Reconnected(
        val previousId: String,
        val phone: SourcePhone,
    ) : PhoneConnectionEvent

    data class InventoryReady(
        val id: String,
    ) : PhoneConnectionEvent
}
