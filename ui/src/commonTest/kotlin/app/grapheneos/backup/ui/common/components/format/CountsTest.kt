package app.grapheneos.backup.ui.common.components.format

import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.connect_choose_body_one
import app.grapheneos.backup.ui.resources.connect_choose_body_other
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

    @Test
    fun englishPluralOf_one_isOne() {
        val line = englishPluralOf(count = 1, one = one, other = other)

        assertEquals(expected = one, actual = line)
    }

    @Test
    fun englishPluralOf_twentyOne_isOther() {
        val line = englishPluralOf(count = 21, one = one, other = other)

        assertEquals(expected = other, actual = line)
    }

    @Test
    fun englishPluralOf_zero_isOther() {
        val line = englishPluralOf(count = 0, one = one, other = other)

        assertEquals(expected = other, actual = line)
    }

    private companion object {
        val one = Res.string.connect_choose_body_one
        val other = Res.string.connect_choose_body_other
    }
}
