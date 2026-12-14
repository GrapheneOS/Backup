package app.grapheneos.backup.ui.connect.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.source.d2d.data.model.PhoneId
import app.grapheneos.backup.source.d2d.data.model.SourcePhone
import app.grapheneos.backup.ui.common.components.PrimaryAction
import app.grapheneos.backup.ui.common.components.WaitingStatus
import app.grapheneos.backup.ui.common.icons.RefreshIcon
import app.grapheneos.backup.ui.connect.screen.model.ConnectUiState
import app.grapheneos.backup.ui.connect.screen.model.TransferStage
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.action_continue
import app.grapheneos.backup.ui.resources.connect_action_allow_again
import app.grapheneos.backup.ui.resources.connect_action_search_again
import app.grapheneos.backup.ui.resources.connect_status_searching
import app.grapheneos.backup.ui.resources.p_access_check_cable
import org.jetbrains.compose.resources.stringResource

private val BarPadding = PaddingValues(top = 12.dp, bottom = 28.dp)
private val BesidePictureBarPadding = PaddingValues(top = 12.dp)
private val NoPadding = PaddingValues()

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
    expanded: Boolean,
    besidePicture: Boolean,
    onContinueClick: () -> Unit,
    onSearchAgainClick: () -> Unit,
    onCheckCableClick: () -> Unit,
    onAllowAgainClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(paddingValues = state.footerPadding(besidePicture = besidePicture)),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val actionModifier = when {
            expanded -> Modifier
            else -> Modifier.weight(1f)
        }

        when (state) {
            ConnectUiState.Searching -> {
                // Indented like the steps above, so the loader lines up with their icons.
                WaitingStatus(
                    label = Res.string.connect_status_searching,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 16.dp),
                )
            }

            ConnectUiState.NotFound -> {
                PrimaryAction(
                    label = Res.string.connect_action_search_again,
                    onClick = onSearchAgainClick,
                    modifier = actionModifier,
                    icon = RefreshIcon,
                )
            }

            is ConnectUiState.Choose -> {
                PrimaryAction(
                    label = Res.string.action_continue,
                    onClick = onContinueClick,
                    modifier = actionModifier,
                )
            }

            is ConnectUiState.AccessAgain -> {
                PrimaryAction(
                    label = Res.string.connect_action_allow_again,
                    onClick = onAllowAgainClick,
                    modifier = actionModifier,
                )
            }

            is ConnectUiState.Declined -> {
                DeclinedActions(
                    onCheckCableClick = onCheckCableClick,
                    onAllowAgainClick = onAllowAgainClick,
                    modifier = Modifier
                        .weight(1f),
                )
            }

            is ConnectUiState.Permission,
            is ConnectUiState.Confirm,
            is ConnectUiState.Reading,
            -> Unit
        }
    }
}

@Composable
private fun DeclinedActions(
    onCheckCableClick: () -> Unit,
    onAllowAgainClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextButton(
            onClick = onCheckCableClick,
        ) {
            Text(
                text = stringResource(Res.string.p_access_check_cable),
            )
        }
        PrimaryAction(
            label = Res.string.connect_action_allow_again,
            onClick = onAllowAgainClick,
        )
    }
}

private fun ConnectUiState.footerPadding(besidePicture: Boolean): PaddingValues {
    val actionPadding = when {
        // TwoPanes keeps a margin under the pane, so the action ends level with the picture.
        besidePicture -> BesidePictureBarPadding
        else -> BarPadding
    }

    return when (this) {
        is ConnectUiState.Permission,
        is ConnectUiState.Confirm,
        is ConnectUiState.Reading,
        -> NoPadding

        ConnectUiState.Searching,
        ConnectUiState.NotFound,
        is ConnectUiState.Choose,
        is ConnectUiState.Declined,
        is ConnectUiState.AccessAgain,
        -> actionPadding
    }
}

@PreviewLightDark
@Composable
private fun ConnectFooterPreview() {
    BackupPreviewTheme {
        ConnectFooter(
            state = ConnectUiState.NotFound,
            expanded = false,
            besidePicture = false,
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
private fun ConnectFooterBesidePicturePreview() {
    BackupPreviewTheme {
        ConnectFooter(
            state = ConnectUiState.NotFound,
            expanded = true,
            besidePicture = true,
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
            expanded = false,
            besidePicture = false,
            onContinueClick = {},
            onSearchAgainClick = {},
            onCheckCableClick = {},
            onAllowAgainClick = {},
            modifier = Modifier
                .padding(horizontal = 24.dp),
        )
    }
}
