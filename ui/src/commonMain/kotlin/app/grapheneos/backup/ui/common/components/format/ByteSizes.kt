package app.grapheneos.backup.ui.common.components.format

private const val UNIT_STEP = 1_000L
private const val TENTHS = 10L

/** Rounds down to one decimal, with the English decimal point that the strings use. */
internal fun byteSizeOf(bytes: Long): ByteSize {
    val size = bytes.coerceAtLeast(minimumValue = 0L)
    val unit = ByteUnit.entries[unitIndexOf(bytes = size)]

    return when (unit) {
        ByteUnit.BYTES -> {
            ByteSize(
                amount = size.toString(),
                unit = unit,
            )
        }

        else -> {
            ByteSize(
                amount = tenthsOf(
                    bytes = size,
                    unitIndex = unit.ordinal,
                ),
                unit = unit,
            )
        }
    }
}

private fun unitIndexOf(bytes: Long): Int {
    var unitIndex = 0
    var whole = bytes

    while (whole >= UNIT_STEP && unitIndex < ByteUnit.entries.lastIndex) {
        whole /= UNIT_STEP
        unitIndex++
    }

    return unitIndex
}

private fun tenthsOf(bytes: Long, unitIndex: Int): String {
    var divisor = 1L

    repeat(times = unitIndex) { divisor *= UNIT_STEP }

    val whole = bytes / divisor
    val tenth = (bytes % divisor) / (divisor / TENTHS)

    return when (tenth) {
        0L -> whole.toString()
        else -> "$whole.$tenth"
    }
}
