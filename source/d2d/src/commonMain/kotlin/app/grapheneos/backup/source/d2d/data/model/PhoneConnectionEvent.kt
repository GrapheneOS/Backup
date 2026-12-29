package app.grapheneos.backup.source.d2d.data.model

public sealed interface PhoneConnectionEvent {
    /**
     * All the phones on the cable now, not only the new ones. One that couldn't switch its USB mode
     * is left out until it is plugged in again, `searchAgain` is called or the events are collected
     * anew.
     */
    public data class Discovery(
        val phones: List<SourcePhone>,
    ) : PhoneConnectionEvent

    /** The answer to the latest `requestPermission` for [id]. */
    public data class PermissionResult(
        val id: PhoneId,
        val granted: Boolean,
    ) : PhoneConnectionEvent

    /**
     * The user allowed access to the phone with [id], which is now asked to switch its USB mode and
     * leaves the cable for that. Either [Reconnected] follows or, when the phone couldn't switch or
     * didn't come back, a [Discovery] without it.
     */
    public data class SwitchStarted(
        val id: PhoneId,
    ) : PhoneConnectionEvent

    /** The phone with [id] accepted the copy, so it starts listing its data. */
    public data class PhoneAccepted(
        val id: PhoneId,
    ) : PhoneConnectionEvent

    /**
     * The phone with [previousId] came back as [phone], with a new id, after the link switched its
     * USB mode. Until this event, every [Discovery] still lists [previousId] and none lists [phone].
     * A phone the user unplugs and plugs in again sends no such event, but a [Discovery] that lists
     * it with a new id.
     *
     * @property hasAccess whether the app may use [phone] without asking the user again.
     */
    public data class Reconnected(
        val previousId: PhoneId,
        val phone: SourcePhone,
        val hasAccess: Boolean,
    ) : PhoneConnectionEvent

    public data class InventoryReady(
        val id: PhoneId,
    ) : PhoneConnectionEvent
}
