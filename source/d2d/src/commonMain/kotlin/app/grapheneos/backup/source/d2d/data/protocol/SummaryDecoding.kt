package app.grapheneos.backup.source.d2d.data.protocol

import app.grapheneos.backup.source.d2d.data.protocol.model.OfferedData
import app.grapheneos.backup.source.d2d.data.protocol.model.OfferedDataType
import app.grapheneos.backup.source.d2d.data.protocol.model.OfferedItem
import app.grapheneos.backup.source.d2d.data.protocol.model.OutgoingPacket
import app.grapheneos.backup.source.d2d.data.protocol.model.ProtocolException

// A phone with 9 GB of data has about 5,000 items, so this is enough for about 900 GB. The limit
// keeps a broken or malicious phone from filling the memory with tiny ones.
private const val MAX_ENTRIES = 500_000

// The numbers that version 26.45.31 of Google Play services uses, as in PacketEncoding.kt.
private const val SUMMARY_FIELD_DATA = 1

private const val DATA_FIELD_TYPE = 1
private const val DATA_FIELD_ITEM = 4

private const val TYPE_FIELD_VALUE = 2

private const val ITEM_FIELD_NAME = 1
private const val ITEM_FIELD_SIZE = 2

/**
 * Reads the answer to [OutgoingPacket.SummaryRequest]: what the other phone has, without the types
 * that this app doesn't copy.
 *
 * @param maxEntries How many types and items together the summary may have. The items of the types
 *   that this app doesn't copy don't count.
 * @throws ProtocolException when the bytes aren't a summary or it has more entries.
 */
internal fun decodeSummary(bytes: ByteArray, maxEntries: Int = MAX_ENTRIES): List<OfferedData> {
    val counter = EntryCounter(maxEntries = maxEntries)

    return ProtobufMessage(encoded = bytes)
        .messages(number = SUMMARY_FIELD_DATA)
        .onEach { counter.countOne() }
        .mapNotNull { data -> decodeOfferedData(data = data, counter = counter) }
        .toList()
}

private fun decodeOfferedData(data: ProtobufMessage, counter: EntryCounter): OfferedData? {
    val typeValue = data.message(number = DATA_FIELD_TYPE)?.integer(number = TYPE_FIELD_VALUE)
    val type = OfferedDataType.entries.find { type -> type.wireValue == typeValue }

    return when (type) {
        null -> null

        else -> {
            OfferedData(
                type = type,
                items = data.messages(number = DATA_FIELD_ITEM)
                    .onEach { counter.countOne() }
                    .map(::decodeItem)
                    .toList(),
            )
        }
    }
}

private fun decodeItem(item: ProtobufMessage): OfferedItem {
    val name = item.text(number = ITEM_FIELD_NAME)
    val sizeBytes = item.integer(number = ITEM_FIELD_SIZE) ?: 0

    if (name.isNullOrEmpty()) {
        throw ProtocolException(message = "An item in the summary has no name")
    }

    if (sizeBytes < 0) {
        throw ProtocolException(message = "An item in the summary has a negative size")
    }

    return OfferedItem(name = name, sizeBytes = sizeBytes)
}

private class EntryCounter(
    private val maxEntries: Int,
) {
    private var count = 0

    fun countOne() {
        count++

        if (count > maxEntries) {
            throw ProtocolException(message = "The summary has more than $maxEntries entries")
        }
    }
}
