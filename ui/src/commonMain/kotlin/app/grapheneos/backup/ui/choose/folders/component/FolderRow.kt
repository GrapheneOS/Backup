package app.grapheneos.backup.ui.choose.folders.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.source.d2d.data.model.FolderPath
import app.grapheneos.backup.ui.choose.data.model.FolderCategory
import app.grapheneos.backup.ui.choose.folders.screen.model.FolderUiModel
import app.grapheneos.backup.ui.common.components.CheckboxListItem
import app.grapheneos.backup.ui.common.components.CircleIcon
import app.grapheneos.backup.ui.common.components.format.byteSizeOf
import app.grapheneos.backup.ui.common.components.format.byteSizeText
import app.grapheneos.backup.ui.common.components.format.englishPluralOf
import app.grapheneos.backup.ui.common.components.format.formatCount
import app.grapheneos.backup.ui.common.components.isLargeFont
import app.grapheneos.backup.ui.common.icons.DraftIcon
import app.grapheneos.backup.ui.common.icons.FolderIcon
import app.grapheneos.backup.ui.common.icons.PhotoLibraryIcon
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import app.grapheneos.backup.ui.core.bodySmallMonospace
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.files_folder_meta_one
import app.grapheneos.backup.ui.resources.files_folder_meta_other
import app.grapheneos.backup.ui.resources.files_root_row
import app.grapheneos.backup.ui.resources.media_folder_meta_one
import app.grapheneos.backup.ui.resources.media_folder_meta_other
import app.grapheneos.backup.ui.resources.photos_root_row
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun FolderRow(
    category: FolderCategory,
    folder: FolderUiModel,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val icon = @Composable {
        CircleIcon(
            icon = folder.icon(category = category),
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    CheckboxListItem(
        checkboxState = ToggleableState(folder.checked),
        onClick = { onCheckedChange(!folder.checked) },
        modifier = modifier,
        // Large text needs the width of the icon, or names like "Screenshots" break in the middle.
        leadingContent = icon.takeUnless { isLargeFont() },
        supportingContent = {
            FolderDetails(
                category = category,
                folder = folder,
            )
        },
    ) {
        Text(
            text = folder.path?.name ?: stringResource(category.rootTitle()),
        )
    }
}

@Composable
private fun FolderDetails(
    category: FolderCategory,
    folder: FolderUiModel,
    modifier: Modifier = Modifier,
) {
    val count = formatCount(count = folder.itemCount)
    val size = byteSizeText(
        size = byteSizeOf(bytes = folder.sizeBytes),
    )

    Column(
        modifier = modifier,
    ) {
        if (folder.path != null && folder.hasRepeatedName) {
            Text(
                text = folder.path.value,
                style = MaterialTheme.typography.bodySmallMonospace,
            )
        }

        Text(
            text = stringResource(category.meta(itemCount = folder.itemCount), count, size),
        )
    }
}

private fun FolderUiModel.icon(category: FolderCategory): ImageVector {
    return when (category) {
        FolderCategory.PHOTOS -> PhotoLibraryIcon

        FolderCategory.FILES -> {
            when (path) {
                null -> DraftIcon
                else -> FolderIcon
            }
        }
    }
}

private fun FolderCategory.rootTitle(): StringResource {
    return when (this) {
        FolderCategory.PHOTOS -> Res.string.photos_root_row
        FolderCategory.FILES -> Res.string.files_root_row
    }
}

private fun FolderCategory.meta(itemCount: Int): StringResource {
    return when (this) {
        FolderCategory.PHOTOS -> {
            englishPluralOf(
                count = itemCount,
                one = Res.string.media_folder_meta_one,
                other = Res.string.media_folder_meta_other,
            )
        }

        FolderCategory.FILES -> {
            englishPluralOf(
                count = itemCount,
                one = Res.string.files_folder_meta_one,
                other = Res.string.files_folder_meta_other,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun FolderRowPreview() {
    BackupPreviewTheme {
        Column(
            modifier = Modifier
                .padding(8.dp),
        ) {
            FolderRow(
                category = FolderCategory.PHOTOS,
                folder = FolderUiModel(
                    path = FolderPath(value = "DCIM/Screenshots"),
                    hasRepeatedName = true,
                    itemCount = 1_204,
                    sizeBytes = 1_100_000_000,
                    checked = true,
                ),
                onCheckedChange = {},
            )
            FolderRow(
                category = FolderCategory.FILES,
                folder = FolderUiModel(
                    path = null,
                    hasRepeatedName = false,
                    itemCount = 1,
                    sizeBytes = 12_000_000,
                    checked = false,
                ),
                onCheckedChange = {},
            )
        }
    }
}
