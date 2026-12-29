package app.grapheneos.backup.ui.choose.folders.screen

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.source.d2d.data.model.FolderPath
import app.grapheneos.backup.ui.choose.category.component.CategoryArrangement
import app.grapheneos.backup.ui.choose.category.component.CategoryFrame
import app.grapheneos.backup.ui.choose.category.component.categoryArrangementOf
import app.grapheneos.backup.ui.choose.category.component.rememberLoaderVisible
import app.grapheneos.backup.ui.choose.data.model.FolderCategory
import app.grapheneos.backup.ui.choose.folders.component.FolderRow
import app.grapheneos.backup.ui.choose.folders.component.SelectAllRow
import app.grapheneos.backup.ui.choose.folders.screen.model.FolderUiModel
import app.grapheneos.backup.ui.choose.folders.screen.model.FoldersUiState
import app.grapheneos.backup.ui.common.components.Footnote
import app.grapheneos.backup.ui.common.components.PlainNote
import app.grapheneos.backup.ui.common.components.WaitingStatus
import app.grapheneos.backup.ui.common.components.format.byteSizeOf
import app.grapheneos.backup.ui.common.components.format.byteSizeText
import app.grapheneos.backup.ui.common.components.format.englishPluralOf
import app.grapheneos.backup.ui.common.components.format.formatCount
import app.grapheneos.backup.ui.common.icons.FolderCopyIcon
import app.grapheneos.backup.ui.common.icons.InfoIcon
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import app.grapheneos.backup.ui.core.PreviewPhoneLayout
import app.grapheneos.backup.ui.core.PreviewPhoneWindow
import app.grapheneos.backup.ui.navigation.WindowLayout
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.cat_files
import app.grapheneos.backup.ui.resources.cat_photos
import app.grapheneos.backup.ui.resources.choose_counting
import app.grapheneos.backup.ui.resources.detail_selected_folders_one
import app.grapheneos.backup.ui.resources.detail_selected_folders_other
import app.grapheneos.backup.ui.resources.files_nothing_found
import app.grapheneos.backup.ui.resources.folders_note
import app.grapheneos.backup.ui.resources.photos_nothing_found
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

internal val PreviewPhotoFolders = FoldersUiState.Counted(
    folders = persistentListOf(
        FolderUiModel(
            path = FolderPath(value = "DCIM/Camera"),
            hasRepeatedName = false,
            itemCount = 6_120,
            sizeBytes = 19_200_000_000,
            checked = true,
        ),
        FolderUiModel(
            path = FolderPath(value = "DCIM/Screenshots"),
            hasRepeatedName = true,
            itemCount = 1_204,
            sizeBytes = 1_100_000_000,
            checked = false,
        ),
        FolderUiModel(
            path = FolderPath(value = "Pictures/Screenshots"),
            hasRepeatedName = true,
            itemCount = 96,
            sizeBytes = 64_000_000,
            checked = true,
        ),
    ),
)

@Composable
internal fun FoldersContent(
    category: FolderCategory,
    state: FoldersUiState,
    layout: WindowLayout,
    onBackClick: () -> Unit,
    onSelectAllClick: () -> Unit,
    onFolderCheckedChange: (FolderPath?, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val arrangement = categoryArrangementOf(layout = layout)
    val subtitle = subtitleText(
        state = state,
    )

    CategoryFrame(
        title = category.title(),
        onBackClick = onBackClick,
        modifier = modifier,
        subtitle = subtitle.takeIf { arrangement.subtitleInTopBar },
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize(),
            contentPadding = arrangement.listPadding(),
        ) {
            if (subtitle != null && !arrangement.subtitleInTopBar) {
                item {
                    Text(
                        text = subtitle,
                        modifier = Modifier
                            .padding(
                                horizontal = 16.dp,
                                vertical = 8.dp,
                            ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            when (state) {
                FoldersUiState.Counting -> countingItem()
                FoldersUiState.NoFolders -> nothingFoundItem(category = category)

                is FoldersUiState.Counted -> {
                    folderItems(
                        category = category,
                        state = state,
                        onSelectAllClick = onSelectAllClick,
                        onFolderCheckedChange = onFolderCheckedChange,
                    )
                }
            }
        }
    }
}

private fun LazyListScope.countingItem() {
    item {
        if (rememberLoaderVisible()) {
            WaitingStatus(
                label = Res.string.choose_counting,
                modifier = Modifier
                    .padding(16.dp),
            )
        }
    }
}

private fun LazyListScope.nothingFoundItem(category: FolderCategory) {
    item {
        PlainNote(
            icon = InfoIcon,
            text = category.nothingFound(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        )
    }
}

private fun LazyListScope.folderItems(
    category: FolderCategory,
    state: FoldersUiState.Counted,
    onSelectAllClick: () -> Unit,
    onFolderCheckedChange: (FolderPath?, Boolean) -> Unit,
) {
    if (state.folders.size > 1) {
        item {
            SelectAllRow(
                selectedCount = state.selectedCount,
                totalCount = state.folders.size,
                totalBytes = state.totalBytes,
                onClick = onSelectAllClick,
            )
        }

        item {
            HorizontalDivider()
        }
    }

    items(
        items = state.folders,
        // A folder path is never empty, so the empty key belongs to the files outside any folder.
        key = { folder -> folder.path?.value.orEmpty() },
    ) { folder ->
        FolderRow(
            category = category,
            folder = folder,
            onCheckedChange = { checked -> onFolderCheckedChange(folder.path, checked) },
        )
    }

    item {
        Footnote(
            icon = FolderCopyIcon,
            text = Res.string.folders_note,
            modifier = Modifier
                .padding(
                    horizontal = 12.dp,
                    vertical = 16.dp,
                ),
        )
    }
}

@Composable
private fun subtitleText(
    state: FoldersUiState,
): String? {
    return when (state) {
        FoldersUiState.Counting,
        FoldersUiState.NoFolders,
        -> null

        is FoldersUiState.Counted -> {
            val text = englishPluralOf(
                count = state.folders.size,
                one = Res.string.detail_selected_folders_one,
                other = Res.string.detail_selected_folders_other,
            )
            val selectedCount = formatCount(count = state.selectedCount)
            val count = formatCount(count = state.folders.size)
            val size = byteSizeText(
                size = byteSizeOf(bytes = state.selectedBytes),
            )

            stringResource(text, selectedCount, count, size)
        }
    }
}

// The rows are wider than other content, so a pressed row has a margin around its contents.
private fun CategoryArrangement.listPadding(): PaddingValues {
    return PaddingValues(
        start = 8.dp,
        top = contentPadding.calculateTopPadding(),
        end = 8.dp,
        bottom = contentPadding.calculateBottomPadding(),
    )
}

private fun FolderCategory.title(): StringResource {
    return when (this) {
        FolderCategory.PHOTOS -> Res.string.cat_photos
        FolderCategory.FILES -> Res.string.cat_files
    }
}

private fun FolderCategory.nothingFound(): StringResource {
    return when (this) {
        FolderCategory.PHOTOS -> Res.string.photos_nothing_found
        FolderCategory.FILES -> Res.string.files_nothing_found
    }
}

@PreviewPhoneWindow
@Composable
private fun FoldersContentPreview() {
    PreviewFoldersContent(
        state = PreviewPhotoFolders,
    )
}

@PreviewPhoneWindow
@Composable
private fun FoldersContentNothingFoundPreview() {
    PreviewFoldersContent(
        state = FoldersUiState.NoFolders,
    )
}

@Composable
private fun PreviewFoldersContent(
    state: FoldersUiState,
    modifier: Modifier = Modifier,
) {
    BackupPreviewTheme(
        modifier = modifier,
    ) {
        FoldersContent(
            category = FolderCategory.PHOTOS,
            state = state,
            layout = PreviewPhoneLayout,
            onBackClick = {},
            onSelectAllClick = {},
            onFolderCheckedChange = { _, _ -> },
        )
    }
}
