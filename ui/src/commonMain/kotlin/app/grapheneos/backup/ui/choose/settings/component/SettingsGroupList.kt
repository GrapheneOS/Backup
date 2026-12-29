package app.grapheneos.backup.ui.choose.settings.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ListItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.source.d2d.data.model.SettingsGroup
import app.grapheneos.backup.ui.choose.settings.screen.model.SettingsGroupUiModel
import app.grapheneos.backup.ui.common.components.SegmentedCheckboxRow
import app.grapheneos.backup.ui.common.components.segmentedListItemShape
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.settings_appearance
import app.grapheneos.backup.ui.resources.settings_appearance_body
import app.grapheneos.backup.ui.resources.settings_text_size
import app.grapheneos.backup.ui.resources.settings_text_size_body
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

internal val PreviewSettingsGroups = persistentListOf(
    SettingsGroupUiModel(group = SettingsGroup.APPEARANCE, checked = true),
    SettingsGroupUiModel(group = SettingsGroup.TEXT_SIZE, checked = false),
)

@Composable
internal fun SettingsGroupList(
    groups: ImmutableList<SettingsGroupUiModel>,
    onGroupCheckedChange: (SettingsGroup, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
    ) {
        groups.forEachIndexed { index, row ->
            SegmentedCheckboxRow(
                title = stringResource(row.group.title()),
                supportingText = stringResource(row.group.body()),
                checked = row.checked,
                shape = segmentedListItemShape(
                    index = index,
                    count = groups.size,
                ),
                onCheckedChange = { checked -> onGroupCheckedChange(row.group, checked) },
            )
        }
    }
}

private fun SettingsGroup.title(): StringResource {
    return when (this) {
        SettingsGroup.APPEARANCE -> Res.string.settings_appearance
        SettingsGroup.TEXT_SIZE -> Res.string.settings_text_size
    }
}

private fun SettingsGroup.body(): StringResource {
    return when (this) {
        SettingsGroup.APPEARANCE -> Res.string.settings_appearance_body
        SettingsGroup.TEXT_SIZE -> Res.string.settings_text_size_body
    }
}

@PreviewLightDark
@Composable
private fun SettingsGroupListPreview() {
    BackupPreviewTheme {
        SettingsGroupList(
            groups = PreviewSettingsGroups,
            onGroupCheckedChange = { _, _ -> },
            modifier = Modifier
                .padding(24.dp),
        )
    }
}
