package app.grapheneos.backup.ui.common.components.format

import org.jetbrains.compose.resources.StringResource

private const val GROUP_SIZE = 3
private const val GROUP_SEPARATOR = ","

/** Groups thousands with the English comma that the strings use, as in "4,812". */
internal fun formatCount(count: Int): String {
    val digits = count.coerceAtLeast(minimumValue = 0).toString()

    return digits
        .reversed()
        .chunked(size = GROUP_SIZE)
        .joinToString(separator = GROUP_SEPARATOR)
        .reversed()
}

// A plurals resource takes the rule of the system language even when only the English text exists.
internal fun englishPluralOf(
    count: Int,
    one: StringResource,
    other: StringResource,
): StringResource {
    return when (count) {
        1 -> one
        else -> other
    }
}
