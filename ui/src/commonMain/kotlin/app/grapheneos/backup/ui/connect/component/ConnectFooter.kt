package app.grapheneos.backup.ui.connect.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.source.d2d.data.model.PhoneId
import app.grapheneos.backup.source.d2d.data.model.SourcePhone
import app.grapheneos.backup.ui.common.components.PrimaryAction
import app.grapheneos.backup.ui.common.components.SmallActionHeight
import app.grapheneos.backup.ui.common.components.WaitingStatus
import app.grapheneos.backup.ui.common.icons.RefreshIcon
import app.grapheneos.backup.ui.connect.screen.model.ConnectUiState
import app.grapheneos.backup.ui.connect.screen.model.TransferStage
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.action_continue
import app.grapheneos.backup.ui.resources.connect_action_allow
import app.grapheneos.backup.ui.resources.connect_action_allow_again
import app.grapheneos.backup.ui.resources.connect_action_search_again
import app.grapheneos.backup.ui.resources.connect_status_searching

private val NoPadding = PaddingValues()

private val PreviewPadding = PaddingValues(top = 12.dp, bottom = 28.dp)

private val PreviewDeclined = ConnectUiState.Declined(
    request = ConnectUiState.Permission(
        phone = SourcePhone(
            id = PhoneId(value = "1"),
            name = "Galaxy S21",
        ),
        next = TransferStage.Confirm,
    ),
)

@Composable
internal fun ConnectFooter(
    state: ConnectUiState,
    stretchActions: Boolean,
    smallActions: Boolean,
    declinedTextActions: Boolean,
    contentPadding: PaddingValues,
    onCloseClick: () -> Unit,
    onContinueClick: () -> Unit,
    onSearchAgainClick: () -> Unit,
    onCheckCableClick: () -> Unit,
    onAllowAgainClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(paddingValues = state.footerPadding(contentPadding = contentPadding)),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FooterActions(
            state = state,
            stretchActions = stretchActions,
            smallActions = smallActions,
            declinedTextActions = declinedTextActions,
            onCloseClick = onCloseClick,
            onContinueClick = onContinueClick,
            onSearchAgainClick = onSearchAgainClick,
            onCheckCableClick = onCheckCableClick,
            onAllowAgainClick = onAllowAgainClick,
        )
    }
}

@Composable
private fun RowScope.FooterActions(
    state: ConnectUiState,
    stretchActions: Boolean,
    smallActions: Boolean,
    declinedTextActions: Boolean,
    onCloseClick: () -> Unit,
    onContinueClick: () -> Unit,
    onSearchAgainClick: () -> Unit,
    onCheckCableClick: () -> Unit,
    onAllowAgainClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val actionModifier = modifier.actionWidth(rowScope = this, stretch = stretchActions)
    val actionHeight = primaryActionHeight(small = smallActions)

    when (state) {
        ConnectUiState.Searching -> {
            SearchingStatus(
                modifier = modifier
                    .weight(1f),
            )
        }

        ConnectUiState.NotFound -> {
            PrimaryAction(
                label = Res.string.connect_action_search_again,
                onClick = onSearchAgainClick,
                modifier = actionModifier,
                height = actionHeight,
                icon = RefreshIcon,
            )
        }

        is ConnectUiState.Choose -> {
            PrimaryAction(
                label = Res.string.action_continue,
                onClick = onContinueClick,
                modifier = actionModifier,
                height = actionHeight,
            )
        }

        is ConnectUiState.Permission -> {
            PrimaryAction(
                label = Res.string.connect_action_allow,
                onClick = onAllowAgainClick,
                modifier = actionModifier,
                height = actionHeight,
            )
        }

        is ConnectUiState.AccessAgain -> {
            PrimaryAction(
                label = Res.string.connect_action_allow_again,
                onClick = onAllowAgainClick,
                modifier = actionModifier,
                height = actionHeight,
            )
        }

        is ConnectUiState.Declined -> {
            DeclinedActions(
                actionHeight = actionHeight,
                textActions = declinedTextActions,
                onCloseClick = onCloseClick,
                onCheckCableClick = onCheckCableClick,
                onAllowAgainClick = onAllowAgainClick,
                modifier = modifier
                    .weight(1f),
            )
        }

        is ConnectUiState.Switching,
        is ConnectUiState.Confirm,
        is ConnectUiState.Reading,
        -> Unit
    }
}

// Indented like the steps above, so the loader lines up with their icons.
@Composable
private fun SearchingStatus(
    modifier: Modifier = Modifier,
) {
    WaitingStatus(
        label = Res.string.connect_status_searching,
        modifier = modifier
            .padding(start = 16.dp),
    )
}

@Composable
private fun DeclinedActions(
    actionHeight: Dp,
    textActions: Boolean,
    onCloseClick: () -> Unit,
    onCheckCableClick: () -> Unit,
    onAllowAgainClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Allow access again wraps below the text buttons when the row is too narrow, as on a phone.
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(
            space = 8.dp,
            alignment = Alignment.End,
        ),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        if (textActions) {
            DeclinedTextActions(
                onCloseClick = onCloseClick,
                onCheckCableClick = onCheckCableClick,
                alignment = Alignment.End,
            )
        }

        PrimaryAction(
            label = Res.string.connect_action_allow_again,
            onClick = onAllowAgainClick,
            height = actionHeight,
        )
    }
}

private fun Modifier.actionWidth(rowScope: RowScope, stretch: Boolean): Modifier {
    return when {
        stretch -> with(rowScope) { weight(1f) }
        else -> this
    }
}

// A large label wraps in a medium button and would push the heading out of a small window.
private fun primaryActionHeight(small: Boolean): Dp {
    return when {
        small -> SmallActionHeight
        else -> ButtonDefaults.MediumContainerHeight
    }
}

private fun ConnectUiState.footerPadding(contentPadding: PaddingValues): PaddingValues {
    return when (this) {
        is ConnectUiState.Switching,
        is ConnectUiState.Confirm,
        is ConnectUiState.Reading,
        -> NoPadding

        ConnectUiState.Searching,
        ConnectUiState.NotFound,
        is ConnectUiState.Choose,
        is ConnectUiState.Permission,
        is ConnectUiState.Declined,
        is ConnectUiState.AccessAgain,
        -> contentPadding
    }
}

@PreviewLightDark
@Composable
private fun ConnectFooterPreview() {
    BackupPreviewTheme {
        ConnectFooter(
            state = ConnectUiState.NotFound,
            stretchActions = true,
            smallActions = false,
            declinedTextActions = true,
            contentPadding = PreviewPadding,
            onCloseClick = {},
            onContinueClick = {},
            onSearchAgainClick = {},
            onCheckCableClick = {},
            onAllowAgainClick = {},
            modifier = Modifier
                .padding(horizontal = 24.dp),
        )
    }
}

@PreviewLightDark
@Composable
private fun ConnectFooterExpandedPreview() {
    BackupPreviewTheme {
        ConnectFooter(
            state = ConnectUiState.NotFound,
            stretchActions = false,
            smallActions = false,
            declinedTextActions = true,
            contentPadding = PreviewPadding,
            onCloseClick = {},
            onContinueClick = {},
            onSearchAgainClick = {},
            onCheckCableClick = {},
            onAllowAgainClick = {},
            modifier = Modifier
                .padding(horizontal = 24.dp),
        )
    }
}

@PreviewLightDark
@Composable
private fun ConnectFooterDeclinedPreview() {
    BackupPreviewTheme {
        ConnectFooter(
            state = PreviewDeclined,
            stretchActions = true,
            smallActions = false,
            declinedTextActions = true,
            contentPadding = PreviewPadding,
            onCloseClick = {},
            onContinueClick = {},
            onSearchAgainClick = {},
            onCheckCableClick = {},
            onAllowAgainClick = {},
            modifier = Modifier
                .padding(horizontal = 24.dp),
        )
    }
}

@PreviewLightDark
@Composable
private fun ConnectFooterDeclinedSmallPreview() {
    BackupPreviewTheme {
        ConnectFooter(
            state = PreviewDeclined,
            stretchActions = true,
            smallActions = true,
            declinedTextActions = false,
            contentPadding = PreviewPadding,
            onCloseClick = {},
            onContinueClick = {},
            onSearchAgainClick = {},
            onCheckCableClick = {},
            onAllowAgainClick = {},
            modifier = Modifier
                .padding(horizontal = 24.dp),
        )
    }
}
