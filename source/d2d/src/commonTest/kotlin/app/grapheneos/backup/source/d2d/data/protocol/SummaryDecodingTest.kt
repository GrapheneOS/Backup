package app.grapheneos.backup.source.d2d.data.protocol

import app.grapheneos.backup.source.d2d.data.protocol.model.OfferedData
import app.grapheneos.backup.source.d2d.data.protocol.model.OfferedDataType
import app.grapheneos.backup.source.d2d.data.protocol.model.OfferedItem
import app.grapheneos.backup.source.d2d.data.protocol.model.ProtocolException
import app.grapheneos.backup.source.d2d.testutil.hexBytes
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

// Google's own compiler made it: protoc --encode. The last type of data, 15, is one that this app
// doesn't copy.
private const val SUMMARY =
    "0a5d0a040a001002222e0a222f73746f726167652f656d756c617465642f302fd0a4d0bed182d0be2f312e6a70" +
        "671080bcc1960baa06017822220a1e2f73746f726167652f656d756c617465642f302f4443494d2f322e6a" +
        "706710013201790a190a02100622130a116f72672e6578616d706c652e6e6f7465730a0e0a02100f22080a" +
        "046361726410011081bcc1960b"

private const val TWO_ITEMS = "0a0e 0a021001 2203 0a0161 2203 0a0162"

internal class SummaryDecodingTest {
    @Test
    fun decodeSummary_severalTypes_returnsTheOnesToCopy() {
        val expected = listOf(
            OfferedData(
                type = OfferedDataType.PHOTOS,
                items = listOf(
                    OfferedItem(name = "/storage/emulated/0/Фото/1.jpg", sizeBytes = 3_000_000_000),
                    OfferedItem(name = "/storage/emulated/0/DCIM/2.jpg", sizeBytes = 1),
                ),
            ),
            OfferedData(
                type = OfferedDataType.APP_DATA,
                items = listOf(OfferedItem(name = "org.example.notes", sizeBytes = 0)),
            ),
        )

        assertEquals(expected = expected, actual = decodeSummary(bytes = hexBytes(SUMMARY)))
    }

    @Test
    fun decodeSummary_everyTypeToCopy_isRecognized() {
        val summary = decodeSummary(
            bytes = hexBytes(
                "0a040a021001 0a040a021002 0a040a021003 0a040a021004 0a040a021005 0a040a021006" +
                    "0a040a021007 0a040a021008 0a040a02100a",
            ),
        )

        assertEquals(
            expected = listOf(
                OfferedDataType.CONTACTS,
                OfferedDataType.PHOTOS,
                OfferedDataType.DOWNLOADS,
                OfferedDataType.DOCUMENTS,
                OfferedDataType.MUSIC,
                OfferedDataType.APP_DATA,
                OfferedDataType.APKS,
                OfferedDataType.MESSAGE_ATTACHMENTS,
                OfferedDataType.VIDEOS,
            ),
            actual = summary.map(OfferedData::type),
        )
    }

    @Test
    fun decodeSummary_empty_returnsNothing() {
        assertEquals(
            expected = emptyList(),
            actual = decodeSummary(bytes = ByteArray(size = 0)),
        )
    }

    @Test
    fun decodeSummary_dataWithoutType_isSkipped() {
        assertEquals(
            expected = emptyList(),
            actual = decodeSummary(bytes = hexBytes("0a05 22030a0161")),
        )
    }

    @Test
    fun decodeSummary_itemWithoutName_fails() {
        assertFailsWith<ProtocolException> {
            decodeSummary(bytes = hexBytes("0a08 0a021001 22021001"))
        }
    }

    @Test
    fun decodeSummary_itemWithEmptyName_fails() {
        assertFailsWith<ProtocolException> {
            decodeSummary(bytes = hexBytes("0a0a 0a021001 2204 0a001001"))
        }
    }

    @Test
    fun decodeSummary_itemWithNegativeSize_fails() {
        assertFailsWith<ProtocolException> {
            decodeSummary(
                bytes = hexBytes(
                    "0a1b 0a021001 2215 0a08636f6e7461637473 10ffffffffffffffffff01",
                ),
            )
        }
    }

    @Test
    fun decodeSummary_asManyEntriesAsAllowed_returnsThem() {
        val summary = decodeSummary(bytes = hexBytes(TWO_ITEMS), maxEntries = 3)

        assertEquals(expected = 2, actual = summary.single().items.size)
    }

    @Test
    fun decodeSummary_tooManyItems_fails() {
        assertFailsWith<ProtocolException> {
            decodeSummary(bytes = hexBytes(TWO_ITEMS), maxEntries = 2)
        }
    }

    @Test
    fun decodeSummary_tooManyTypes_fails() {
        assertFailsWith<ProtocolException> {
            decodeSummary(bytes = hexBytes("0a040a021001 0a040a021002"), maxEntries = 1)
        }
    }
}
