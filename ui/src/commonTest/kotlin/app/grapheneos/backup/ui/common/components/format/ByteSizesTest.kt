package app.grapheneos.backup.ui.common.components.format

import kotlin.test.Test
import kotlin.test.assertEquals

internal class ByteSizesTest {
    @Test
    fun byteSizeOf_underOneKilobyte_keepsWholeBytes() {
        val size = byteSizeOf(bytes = 999L)

        assertEquals(expected = ByteSize(amount = "999", unit = ByteUnit.BYTES), actual = size)
    }

    @Test
    fun byteSizeOf_zero_isZeroBytes() {
        val size = byteSizeOf(bytes = 0L)

        assertEquals(expected = ByteSize(amount = "0", unit = ByteUnit.BYTES), actual = size)
    }

    @Test
    fun byteSizeOf_negative_isZeroBytes() {
        val size = byteSizeOf(bytes = -1L)

        assertEquals(expected = ByteSize(amount = "0", unit = ByteUnit.BYTES), actual = size)
    }

    @Test
    fun byteSizeOf_wholeUnit_dropsTheDecimal() {
        val size = byteSizeOf(bytes = 1_000L)

        assertEquals(expected = ByteSize(amount = "1", unit = ByteUnit.KILOBYTES), actual = size)
    }

    @Test
    fun byteSizeOf_halfUnit_keepsOneDecimal() {
        val size = byteSizeOf(bytes = 1_500L)

        assertEquals(expected = ByteSize(amount = "1.5", unit = ByteUnit.KILOBYTES), actual = size)
    }

    @Test
    fun byteSizeOf_justBelowNextTenth_roundsDown() {
        val size = byteSizeOf(bytes = 1_999L)

        assertEquals(expected = ByteSize(amount = "1.9", unit = ByteUnit.KILOBYTES), actual = size)
    }

    @Test
    fun byteSizeOf_justBelowNextUnit_staysInTheSmallerUnit() {
        val size = byteSizeOf(bytes = 999_999L)

        assertEquals(
            expected = ByteSize(amount = "999.9", unit = ByteUnit.KILOBYTES),
            actual = size,
        )
    }

    @Test
    fun byteSizeOf_underOneTenth_dropsTheDecimal() {
        val size = byteSizeOf(bytes = 2_050_000L)

        assertEquals(expected = ByteSize(amount = "2", unit = ByteUnit.MEGABYTES), actual = size)
    }

    @Test
    fun byteSizeOf_gigabytes_picksGigabytes() {
        val size = byteSizeOf(bytes = 3_400_000_000L)

        assertEquals(expected = ByteSize(amount = "3.4", unit = ByteUnit.GIGABYTES), actual = size)
    }

    @Test
    fun byteSizeOf_terabytes_picksTerabytes() {
        val size = byteSizeOf(bytes = 12_000_000_000_000L)

        assertEquals(expected = ByteSize(amount = "12", unit = ByteUnit.TERABYTES), actual = size)
    }

    @Test
    fun byteSizeOf_beyondTerabytes_staysInTerabytes() {
        val size = byteSizeOf(bytes = 5_000_000_000_000_000L)

        assertEquals(expected = ByteSize(amount = "5000", unit = ByteUnit.TERABYTES), actual = size)
    }
}
