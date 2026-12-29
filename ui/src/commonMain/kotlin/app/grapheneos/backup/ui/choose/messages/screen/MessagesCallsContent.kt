package app.grapheneos.backup.ui.choose.messages.screen

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import app.grapheneos.backup.ui.choose.category.component.CategoryScaffold
import app.grapheneos.backup.ui.choose.data.model.MessagesPart
import app.grapheneos.backup.ui.choose.messages.component.MessagesCallsList
import app.grapheneos.backup.ui.choose.messages.component.PreviewMessagesCallsUiState
import app.grapheneos.backup.ui.choose.messages.screen.model.MessagesCallsUiState
import app.grapheneos.backup.ui.common.components.PlainNote
import app.grapheneos.backup.ui.common.icons.InfoIcon
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import app.grapheneos.backup.ui.core.PreviewPhoneWindow
import app.grapheneos.backup.ui.navigation.WindowLayout
import app.grapheneos.backup.ui.navigation.WindowWidthClass
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.cat_messages_calls
import app.grapheneos.backup.ui.resources.msgs_whole_note

private val PreviewPhoneLayout = WindowLayout(
    widthClass = WindowWidthClass.Compact,
    short = false,
)

@Composable
internal fun MessagesCallsContent(
    state: MessagesCallsUiState,
    layout: WindowLayout,
    onBackClick: () -> Unit,
    onPartCheckedChange: (MessagesPart, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    CategoryScaffold(
        title = Res.string.cat_messages_calls,
        layout = layout,
        onBackClick = onBackClick,
        modifier = modifier,
    ) {
        MessagesCallsList(
            state = state,
            onPartCheckedChange = onPartCheckedChange,
        )
        PlainNote(
            icon = InfoIcon,
            text = Res.string.msgs_whole_note,
            modifier = Modifier
                .fillMaxWidth(),
        )
    }
}

@PreviewPhoneWindow
@Composable
private fun MessagesCallsContentPreview() {
    PreviewMessagesCallsContent(
        state = PreviewMessagesCallsUiState,
    )
}

@PreviewPhoneWindow
@Composable
private fun MessagesCallsContentSmsOffPreview() {
    PreviewMessagesCallsContent(
        state = PreviewMessagesCallsUiState.copy(smsChecked = false),
    )
}

@PreviewPhoneWindow
@Composable
private fun MessagesCallsContentCountingPreview() {
    PreviewMessagesCallsContent(
        state = PreviewMessagesCallsUiState.copy(counts = null),
    )
}

@Composable
private fun PreviewMessagesCallsContent(
    state: MessagesCallsUiState,
    modifier: Modifier = Modifier,
) {
    BackupPreviewTheme(
        modifier = modifier,
    ) {
        MessagesCallsContent(
            state = state,
            layout = PreviewPhoneLayout,
            onBackClick = {},
            onPartCheckedChange = { _, _ -> },
        )
    }
}
