package app.grapheneos.backup.ui.common.components.format

import kotlin.test.Test
import kotlin.test.assertEquals

internal class CountsTest {
    @Test
    fun formatCount_underOneThousand_hasNoSeparator() {
        val text = formatCount(count = 312)

        assertEquals(expected = "312", actual = text)
    }

    @Test
    fun formatCount_thousands_groupsThreeDigits() {
        val text = formatCount(count = 4_812)

        assertEquals(expected = "4,812", actual = text)
    }

    @Test
    fun formatCount_millions_groupsEveryThreeDigits() {
        val text = formatCount(count = 1_234_567)

        assertEquals(expected = "1,234,567", actual = text)
    }

    @Test
    fun formatCount_negative_isZero() {
        val text = formatCount(count = -1)

        assertEquals(expected = "0", actual = text)
    }
}
