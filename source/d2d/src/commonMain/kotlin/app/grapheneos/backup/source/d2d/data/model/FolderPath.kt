package app.grapheneos.backup.source.d2d.data.model

import kotlin.jvm.JvmInline

private val UNSAFE_SEGMENTS = setOf("", ".", "..")

/**
 * A folder relative to the storage root, such as "DCIM/Camera". The other phone sends it, so a path
 * that could lead outside the root, such as "../data" or "/data", is rejected.
 *
 * The value has no slash at the end. MediaStore returns "DCIM/Camera/", so remove that slash first.
 * For the storage root it returns "/", which is a null [Folder.path].
 *
 * @throws IllegalArgumentException when a part between slashes is empty, "." or "..".
 */
@JvmInline
public value class FolderPath(
    public val value: String,
) {
    public val name: String
        get() {
            return value.substringAfterLast(delimiter = '/')
        }

    init {
        require(value.split('/').none { segment -> segment in UNSAFE_SEGMENTS }) {
            "Not a path inside the storage root"
        }
    }
}
