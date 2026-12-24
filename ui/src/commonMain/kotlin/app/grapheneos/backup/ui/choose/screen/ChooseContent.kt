package app.grapheneos.backup.ui.choose.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.ui.choose.component.CategoryRow
import app.grapheneos.backup.ui.choose.component.InventoryFailedPanes
import app.grapheneos.backup.ui.choose.component.StorageCard
import app.grapheneos.backup.ui.choose.screen.model.CategorySummary
import app.grapheneos.backup.ui.choose.screen.model.CategoryUiModel
import app.grapheneos.backup.ui.choose.screen.model.ChooseUiState
import app.grapheneos.backup.ui.choose.screen.model.MessagesCallsIncluded
import app.grapheneos.backup.ui.choose.screen.model.StorageSelection
import app.grapheneos.backup.ui.choose.screen.model.StorageUiModel
import app.grapheneos.backup.ui.common.components.IllustratedPanes
import app.grapheneos.backup.ui.common.components.PrimaryAction
import app.grapheneos.backup.ui.common.components.ScreenFrame
import app.grapheneos.backup.ui.common.components.ShortTwoPanesPadding
import app.grapheneos.backup.ui.common.components.TwoPanes
import app.grapheneos.backup.ui.common.components.segmentedListItemShapes
import app.grapheneos.backup.ui.common.icons.RefreshIcon
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import app.grapheneos.backup.ui.core.PreviewPhoneLandscapeWindow
import app.grapheneos.backup.ui.core.PreviewPhoneWindow
import app.grapheneos.backup.ui.navigation.WindowLayout
import app.grapheneos.backup.ui.navigation.WindowWidthClass
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.action_try_again
import app.grapheneos.backup.ui.resources.choose_action_start
import app.grapheneos.backup.ui.resources.choose_body
import app.grapheneos.backup.ui.resources.choose_title_device
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private val PreviewLayout = WindowLayout(
    widthClass = WindowWidthClass.Compact,
    short = false,
)

private val PreviewShortLayout = WindowLayout(
    widthClass = WindowWidthClass.Expanded,
    short = true,
)

private val PreviewCategories = persistentListOf(
    CategoryUiModel(
        category = DataCategory.CONTACTS,
        checked = true,
        summary = CategorySummary.Contacts(
            count = 312,
            accounts = persistentListOf("Google", "phone"),
            sizeBytes = 40_000_000,
        ),
    ),
    CategoryUiModel(
        category = DataCategory.MESSAGES_CALLS,
        checked = true,
        summary = CategorySummary.MessagesCalls(
            smsCount = 4_812,
            callCount = 1_240,
            included = MessagesCallsIncluded.SMS_AND_CALLS,
            sizeBytes = 560_000_000,
        ),
    ),
    CategoryUiModel(
        category = DataCategory.APPS,
        checked = true,
        summary = CategorySummary.Apps(
            count = 47,
            withDataCount = 32,
            sizeBytes = 2_100_000_000,
        ),
    ),
    CategoryUiModel(
        category = DataCategory.PHOTOS,
        checked = true,
        summary = CategorySummary.Photos(
            count = 8_412,
            sizeBytes = 23_400_000_000,
        ),
    ),
    CategoryUiModel(
        category = DataCategory.FILES,
        checked = true,
        summary = CategorySummary.Files(
            sizeBytes = 1_800_000_000,
        ),
    ),
    CategoryUiModel(
        category = DataCategory.SETTINGS,
        checked = true,
        summary = CategorySummary.Settings(
            groupCount = 2,
            selectedGroupCount = 2,
            sizeBytes = 1_000_000,
        ),
    ),
)

private val PreviewState = ChooseUiState.Choosing(
    categories = PreviewCategories,
    storage = StorageUiModel(
        selection = StorageSelection.Selected(
            bytes = 27_900_000_000,
            freeSpaceFraction = 0.3f,
        ),
        freeBytes = 98_000_000_000,
    ),
    connected = true,
)

@Composable
internal fun ChooseContent(
    state: ChooseUiState,
    layout: WindowLayout,
    onCategoryClick: (DataCategory) -> Unit,
    onCategoryCheckedChange: (DataCategory, Boolean) -> Unit,
    onStartTransferClick: () -> Unit,
    onTryAgainClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenFrame(
        modifier = modifier,
    ) {
        when (state) {
            is ChooseUiState.Choosing -> {
                ChoosingPanes(
                    state = state,
                    layout = layout,
                    onCategoryClick = onCategoryClick,
                    onCategoryCheckedChange = onCategoryCheckedChange,
                    onStartTransferClick = onStartTransferClick,
                )
            }

            is ChooseUiState.InventoryFailed -> {
                val arrangement = inventoryFailedArrangementOf(
                    layout = layout,
                    typography = MaterialTheme.typography,
                )

                InventoryFailedPanes(
                    layout = layout,
                    titleStyle = arrangement.titleStyle,
                    contentPadding = arrangement.textPadding,
                    footer = {
                        ChooseFooter(
                            label = Res.string.action_try_again,
                            arrangement = arrangement,
                            onClick = onTryAgainClick,
                            icon = RefreshIcon,
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun ChoosingPanes(
    state: ChooseUiState.Choosing,
    layout: WindowLayout,
    onCategoryClick: (DataCategory) -> Unit,
    onCategoryCheckedChange: (DataCategory, Boolean) -> Unit,
    onStartTransferClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val arrangement = chooseArrangementOf(
        layout = layout,
        typography = MaterialTheme.typography,
    )
    val heading = @Composable {
        ChooseHeading(
            titleStyle = arrangement.titleStyle,
        )
    }
    val details = @Composable {
        ChooseDetails(
            state = state,
            onCategoryClick = onCategoryClick,
            onCategoryCheckedChange = onCategoryCheckedChange,
        )
    }
    val footer = @Composable {
        ChooseFooter(
            label = Res.string.choose_action_start,
            arrangement = arrangement,
            onClick = onStartTransferClick,
            enabled = state.canStartTransfer,
        )
    }

    when {
        arrangement.headingBesideList -> {
            HeadingBesideList(
                headingPadding = arrangement.textPadding,
                heading = heading,
                details = details,
                footer = footer,
                modifier = modifier,
            )
        }

        else -> {
            // Until wide windows get the list-detail layout, a category opens full screen.
            IllustratedPanes(
                layout = layout,
                contentPadding = arrangement.textPadding,
                scrollState = rememberScrollState(),
                heading = heading,
                details = details,
                modifier = modifier,
                footer = footer,
            )
        }
    }
}

@Composable
private fun HeadingBesideList(
    headingPadding: PaddingValues,
    heading: @Composable () -> Unit,
    details: @Composable () -> Unit,
    footer: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    TwoPanes(
        start = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(paddingValues = headingPadding),
            ) {
                heading()
            }
        },
        end = {
            Column {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(top = 8.dp, bottom = 16.dp),
                ) {
                    details()
                }
                footer()
            }
        },
        modifier = modifier,
        shortContentPadding = ShortTwoPanesPadding,
    )
}

@Composable
private fun ChooseHeading(
    titleStyle: TextStyle,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(Res.string.choose_title_device),
            modifier = Modifier
                .semantics { heading() },
            style = titleStyle,
        )
        Text(
            text = stringResource(Res.string.choose_body),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

@Composable
private fun ChooseDetails(
    state: ChooseUiState.Choosing,
    onCategoryClick: (DataCategory) -> Unit,
    onCategoryCheckedChange: (DataCategory, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        CategoryList(
            categories = state.categories,
            onCategoryClick = onCategoryClick,
            onCategoryCheckedChange = onCategoryCheckedChange,
        )
        StorageCard(
            storage = state.storage,
            modifier = Modifier
                .fillMaxWidth(),
        )
    }
}

@Composable
private fun CategoryList(
    categories: ImmutableList<CategoryUiModel>,
    onCategoryClick: (DataCategory) -> Unit,
    onCategoryCheckedChange: (DataCategory, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
    ) {
        categories.forEachIndexed { index, row ->
            CategoryRow(
                row = row,
                shapes = segmentedListItemShapes(index = index, count = categories.size),
                onClick = { onCategoryClick(row.category) },
                onCheckedChange = { checked -> onCategoryCheckedChange(row.category, checked) },
            )
        }
    }
}

@Composable
private fun ChooseFooter(
    label: StringResource,
    arrangement: ChooseArrangement,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(paddingValues = arrangement.footerPadding),
        horizontalArrangement = Arrangement.End,
    ) {
        val actionModifier = when {
            arrangement.fullWidthAction -> Modifier.weight(1f)
            else -> Modifier
        }

        PrimaryAction(
            label = label,
            onClick = onClick,
            modifier = actionModifier,
            enabled = enabled,
            height = arrangement.actionHeight,
            icon = icon,
        )
    }
}

@PreviewPhoneWindow
@Composable
private fun ChooseContentPreview() {
    PreviewChooseContent(
        state = PreviewState,
    )
}

@PreviewPhoneLandscapeWindow
@Composable
private fun ChooseContentShortPreview() {
    PreviewChooseContent(
        state = PreviewState,
        layout = PreviewShortLayout,
    )
}

@PreviewPhoneWindow
@Composable
private fun ChooseContentCountingPreview() {
    PreviewChooseContent(
        state = ChooseUiState.Choosing(
            categories = PreviewCategories
                .map { row -> row.copy(summary = null) }
                .toPersistentList(),
            storage = StorageUiModel(
                selection = StorageSelection.Counting,
                freeBytes = 98_000_000_000,
            ),
            connected = true,
        ),
    )
}

@PreviewPhoneWindow
@Composable
private fun ChooseContentNothingSelectedPreview() {
    PreviewChooseContent(
        state = ChooseUiState.Choosing(
            categories = PreviewCategories
                .map { row -> row.copy(checked = false) }
                .toPersistentList(),
            storage = StorageUiModel(
                selection = StorageSelection.Empty,
                freeBytes = 98_000_000_000,
            ),
            connected = true,
        ),
    )
}

@PreviewPhoneWindow
@Composable
private fun ChooseContentInventoryFailedPreview() {
    PreviewChooseContent(
        state = ChooseUiState.InventoryFailed(
            freeBytes = 98_000_000_000,
        ),
    )
}

@PreviewPhoneLandscapeWindow
@Composable
private fun ChooseContentInventoryFailedShortPreview() {
    PreviewChooseContent(
        state = ChooseUiState.InventoryFailed(
            freeBytes = 98_000_000_000,
        ),
        layout = PreviewShortLayout,
    )
}

@Composable
private fun PreviewChooseContent(
    state: ChooseUiState,
    modifier: Modifier = Modifier,
    layout: WindowLayout = PreviewLayout,
) {
    BackupPreviewTheme(
        modifier = modifier,
    ) {
        ChooseContent(
            state = state,
            layout = layout,
            onCategoryClick = {},
            onCategoryCheckedChange = { _, _ -> },
            onStartTransferClick = {},
            onTryAgainClick = {},
        )
    }
}
