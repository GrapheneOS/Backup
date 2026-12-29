package app.grapheneos.backup.ui.choose.category.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import app.grapheneos.backup.ui.common.components.PlainNote
import app.grapheneos.backup.ui.common.icons.InfoIcon
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import app.grapheneos.backup.ui.core.PreviewPhoneLayout
import app.grapheneos.backup.ui.core.PreviewPhoneWindow
import app.grapheneos.backup.ui.navigation.WindowLayout
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.cat_messages_calls
import app.grapheneos.backup.ui.resources.msgs_whole_note
import org.jetbrains.compose.resources.StringResource

/** A category with a few elements in [content], which stand one below another and scroll together. */
@Composable
internal fun CategoryScaffold(
    title: StringResource,
    layout: WindowLayout,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val arrangement = categoryArrangementOf(layout = layout)

    CategoryFrame(
        title = title,
        onBackClick = onBackClick,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    paddingValues = arrangement.contentPadding,
                ),
            verticalArrangement = Arrangement.spacedBy(arrangement.itemSpacing),
        ) {
            content()
        }
    }
}

@PreviewPhoneWindow
@Composable
private fun CategoryScaffoldPreview() {
    BackupPreviewTheme {
        CategoryScaffold(
            title = Res.string.cat_messages_calls,
            layout = PreviewPhoneLayout,
            onBackClick = {},
        ) {
            PlainNote(
                icon = InfoIcon,
                text = Res.string.msgs_whole_note,
                modifier = Modifier
                    .fillMaxWidth(),
            )
        }
    }
}
