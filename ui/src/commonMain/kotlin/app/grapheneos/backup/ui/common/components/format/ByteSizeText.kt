package app.grapheneos.backup.ui.common.components.format

import androidx.compose.runtime.Composable
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.label_size_bytes
import app.grapheneos.backup.ui.resources.label_size_gigabytes
import app.grapheneos.backup.ui.resources.label_size_kilobytes
import app.grapheneos.backup.ui.resources.label_size_megabytes
import app.grapheneos.backup.ui.resources.label_size_terabytes
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun byteSizeText(
    size: ByteSize,
): String {
    return stringResource(unitResourceOf(unit = size.unit), size.amount)
}

private fun unitResourceOf(unit: ByteUnit): StringResource {
    return when (unit) {
        ByteUnit.BYTES -> Res.string.label_size_bytes
        ByteUnit.KILOBYTES -> Res.string.label_size_kilobytes
        ByteUnit.MEGABYTES -> Res.string.label_size_megabytes
        ByteUnit.GIGABYTES -> Res.string.label_size_gigabytes
        ByteUnit.TERABYTES -> Res.string.label_size_terabytes
    }
}
