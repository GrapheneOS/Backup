package app.grapheneos.backup.source.d2d.data.model

/**
 * One stay of a device on the cable. A phone that is plugged in again often gets the same [path],
 * so the id also counts how often a device has left that path. The count starts at zero in every
 * collection of `observeDevices`, so the same id can name another stay in another collection.
 */
@JvmInline
public value class UsbDeviceId(
    public val value: String,
) {
    public constructor(path: String, departureCount: Int) :
        this(value = "$path$SEPARATOR$departureCount")

    /** The key of the device in Android's list. */
    public val path: String
        get() {
            return value.substringBeforeLast(delimiter = SEPARATOR)
        }

    private companion object {
        private const val SEPARATOR = '#'
    }
}
