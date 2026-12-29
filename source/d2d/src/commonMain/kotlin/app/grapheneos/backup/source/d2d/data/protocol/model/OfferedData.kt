package app.grapheneos.backup.source.d2d.data.protocol.model

internal data class OfferedData(
    val type: OfferedDataType,
    val items: List<OfferedItem>,
)
