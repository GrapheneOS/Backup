package app.grapheneos.backup.source.d2d.data.model

public sealed interface PhoneConnectionEvent {
    /** All the phones on the cable now, not only the new ones. */
    public data class Discovery(
        val phones: List<SourcePhone>,
    ) : PhoneConnectionEvent

    /** The answer to the system prompt that `requestPermission` shows. */
    public data class PermissionResult(
        val id: PhoneId,
        val granted: Boolean,
    ) : PhoneConnectionEvent

    /** The phone with [id] accepted the copy, so it starts listing its data. */
    public data class PhoneAccepted(
        val id: PhoneId,
    ) : PhoneConnectionEvent

    /** The phone with [previousId] came back on the cable as [phone], with a new id. */
    public data class Reconnected(
        val previousId: PhoneId,
        val phone: SourcePhone,
    ) : PhoneConnectionEvent

    public data class InventoryReady(
        val id: PhoneId,
    ) : PhoneConnectionEvent
}
