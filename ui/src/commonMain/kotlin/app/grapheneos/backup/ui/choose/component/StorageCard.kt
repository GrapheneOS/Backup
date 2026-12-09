package app.grapheneos.backup.ui.choose.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.choose.screen.model.StorageSelection
import app.grapheneos.backup.ui.choose.screen.model.StorageUiModel
import app.grapheneos.backup.ui.common.components.format.byteSizeOf
import app.grapheneos.backup.ui.common.components.format.byteSizeText
import app.grapheneos.backup.ui.common.icons.HardDrive2Icon
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.choose_counting
import app.grapheneos.backup.ui.resources.storage_free_device
import app.grapheneos.backup.ui.resources.storage_nothing
import app.grapheneos.backup.ui.resources.storage_selected
import org.jetbrains.compose.resources.stringResource

private val SplitBarHeight = 8.dp
private val SplitBarGap = 4.dp
private const val SPLIT_BAR_MIN_PART_FRACTION = 0.03f

@Composable
internal fun StorageCard(
    storage: StorageUiModel,
    modifier: Modifier = Modifier,
) {
    val freeBytes = storage.freeBytes

    Surface(
        modifier = modifier
            .semantics(
                mergeDescendants = true,
            ) {},
        shape = MaterialTheme.shapes.largeIncreased,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = HardDrive2Icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Column {
                    Text(
                        text = selectionLine(
                            selection = storage.selection,
                        ),
                        style = MaterialTheme.typography.labelLarge,
                    )

                    if (freeBytes != null) {
                        Text(
                            text = freeLine(
                                freeBytes = freeBytes,
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }

            if (freeBytes != null) {
                SplitBar(
                    fraction = freeSpaceFractionOf(
                        selection = storage.selection,
                    ),
                )
            }
        }
    }
}

@Composable
private fun SplitBar(
    fraction: Float,
    modifier: Modifier = Modifier,
) {
    val selected = when {
        fraction <= 0f -> 0f

        fraction >= 1f -> 1f

        else -> {
            fraction.coerceIn(
                minimumValue = SPLIT_BAR_MIN_PART_FRACTION,
                maximumValue = 1f - SPLIT_BAR_MIN_PART_FRACTION,
            )
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(SplitBarHeight),
        horizontalArrangement = Arrangement.spacedBy(SplitBarGap),
    ) {
        // A weight must be positive, so an empty part is left out instead.
        if (selected > 0f) {
            Box(
                modifier = Modifier
                    .weight(selected)
                    .fillMaxHeight()
                    .background(
                        color = MaterialTheme.colorScheme.primary,
                        shape = CircleShape,
                    ),
            )
        }

        if (selected < 1f) {
            Box(
                modifier = Modifier
                    .weight(1f - selected)
                    .fillMaxHeight()
                    .background(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = CircleShape,
                    ),
            )
        }
    }
}

private fun freeSpaceFractionOf(selection: StorageSelection): Float {
    return when (selection) {
        StorageSelection.Empty,
        StorageSelection.Counting,
        -> 0f

        // The bar shows only once the free space, and with it the fraction, is known.
        is StorageSelection.Selected -> selection.freeSpaceFraction ?: 0f
    }
}

@Composable
private fun selectionLine(
    selection: StorageSelection,
): String {
    return when (selection) {
        StorageSelection.Empty -> stringResource(Res.string.storage_nothing)

        StorageSelection.Counting -> stringResource(Res.string.choose_counting)

        is StorageSelection.Selected -> {
            val size = byteSizeText(
                size = byteSizeOf(bytes = selection.bytes),
            )

            stringResource(Res.string.storage_selected, size)
        }
    }
}

@Composable
private fun freeLine(
    freeBytes: Long,
): String {
    val size = byteSizeText(
        size = byteSizeOf(bytes = freeBytes),
    )

    return stringResource(Res.string.storage_free_device, size)
}

@PreviewLightDark
@Composable
private fun StorageCardSelectedPreview() {
    PreviewStorageCard(
        storage = StorageUiModel(
            selection = StorageSelection.Selected(
                bytes = 27_900_000_000,
                freeSpaceFraction = 0.3f,
            ),
            freeBytes = 98_000_000_000,
        ),
    )
}

@PreviewLightDark
@Composable
private fun StorageCardNothingPreview() {
    PreviewStorageCard(
        storage = StorageUiModel(
            selection = StorageSelection.Empty,
            freeBytes = 98_000_000_000,
        ),
    )
}

@PreviewLightDark
@Composable
private fun StorageCardCountingPreview() {
    PreviewStorageCard(
        storage = StorageUiModel(
            selection = StorageSelection.Counting,
            freeBytes = null,
        ),
    )
}

@Composable
private fun PreviewStorageCard(
    storage: StorageUiModel,
    modifier: Modifier = Modifier,
) {
    BackupPreviewTheme(
        modifier = modifier,
    ) {
        StorageCard(
            storage = storage,
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
        )
    }
}
