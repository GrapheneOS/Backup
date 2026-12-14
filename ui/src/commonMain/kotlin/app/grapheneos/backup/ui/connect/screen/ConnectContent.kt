package app.grapheneos.backup.ui.connect.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import app.grapheneos.backup.source.d2d.data.model.PhoneId
import app.grapheneos.backup.source.d2d.data.model.SourcePhone
import app.grapheneos.backup.ui.common.components.CloseButton
import app.grapheneos.backup.ui.common.components.HexagonIcon
import app.grapheneos.backup.ui.common.components.IllustratedPanes
import app.grapheneos.backup.ui.common.components.ReadingStatus
import app.grapheneos.backup.ui.common.components.ScreenFrame
import app.grapheneos.backup.ui.common.components.SinglePaneMaxWidth
import app.grapheneos.backup.ui.common.icons.UsbIcon
import app.grapheneos.backup.ui.connect.component.ConnectDetails
import app.grapheneos.backup.ui.connect.component.ConnectFooter
import app.grapheneos.backup.ui.connect.component.ConnectionPicture
import app.grapheneos.backup.ui.connect.screen.model.ConnectUiState
import app.grapheneos.backup.ui.connect.screen.model.TransferStage
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.connect_again_title
import app.grapheneos.backup.ui.resources.connect_choose_title
import app.grapheneos.backup.ui.resources.connect_confirm_title
import app.grapheneos.backup.ui.resources.connect_notfound_title
import app.grapheneos.backup.ui.resources.connect_permission_title
import app.grapheneos.backup.ui.resources.connect_reading_body
import app.grapheneos.backup.ui.resources.connect_reading_hint
import app.grapheneos.backup.ui.resources.connect_reading_title
import app.grapheneos.backup.ui.resources.connect_title
import app.grapheneos.backup.ui.resources.p_access_title
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.stringResource

internal const val DECLINED_ICON_TAG = "declinedIcon"

private val DeclinedIconSize = 64.dp

private val CloseButtonInset = 4.dp
private val CloseButtonSize = 48.dp
private val CloseButtonEnd = CloseButtonInset + CloseButtonSize

private val PreviewWindowSize = DpSize(width = 412.dp, height = 880.dp)

private val PreviewPhones = persistentListOf(
    SourcePhone(
        id = PhoneId(value = "1"),
        name = "Galaxy S21",
        detail = "Android 15 · USB",
    ),
    SourcePhone(
        id = PhoneId(value = "2"),
        name = "Galaxy A54",
        detail = "Android 14 · USB",
    ),
)

private val PreviewPermission = ConnectUiState.Permission(
    phone = PreviewPhones.first(),
    next = TransferStage.Confirm,
)

@Composable
internal fun ConnectContent(
    state: ConnectUiState,
    expanded: Boolean,
    short: Boolean,
    onCloseClick: () -> Unit,
    onPhoneClick: (SourcePhone) -> Unit,
    onContinueClick: () -> Unit,
    onSearchAgainClick: () -> Unit,
    onCheckCableClick: () -> Unit,
    onAllowAgainClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenFrame(
        modifier = modifier,
    ) {
        // Close comes first so keyboard focus reaches it first; zIndex keeps it above scrolled content.
        if (state is ConnectUiState.Declined) {
            CloseButton(
                onClick = onCloseClick,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .zIndex(1f)
                    .padding(horizontal = CloseButtonInset, vertical = 8.dp),
            )
        }

        when (state) {
            is ConnectUiState.Reading -> {
                ReadingStatus(
                    title = Res.string.connect_reading_title,
                    body = Res.string.connect_reading_body,
                    hint = Res.string.connect_reading_hint,
                )
            }

            else -> {
                ConnectionPanes(
                    state = state,
                    expanded = expanded,
                    short = short,
                    onPhoneClick = onPhoneClick,
                    onContinueClick = onContinueClick,
                    onSearchAgainClick = onSearchAgainClick,
                    onCheckCableClick = onCheckCableClick,
                    onAllowAgainClick = onAllowAgainClick,
                )
            }
        }
    }
}

@Composable
private fun ConnectionPanes(
    state: ConnectUiState,
    expanded: Boolean,
    short: Boolean,
    onPhoneClick: (SourcePhone) -> Unit,
    onContinueClick: () -> Unit,
    onSearchAgainClick: () -> Unit,
    onCheckCableClick: () -> Unit,
    onAllowAgainClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasPicture = state.hasPicture()
    val besidePicture = expanded && hasPicture
    val headingStyle = when {
        besidePicture -> MaterialTheme.typography.headlineMediumEmphasized
        else -> MaterialTheme.typography.headlineLargeEmphasized
    }
    val picture = @Composable { pictureModifier: Modifier ->
        ConnectionPicture(
            state = state,
            modifier = pictureModifier,
        )
    }

    BoxWithConstraints(
        modifier = modifier,
    ) {
        // The single pane is centred, so only a narrow window starts its text under Close.
        val textStart = (maxWidth - SinglePaneMaxWidth) / 2 + 24.dp
        val textUnderClose = state is ConnectUiState.Declined && textStart < CloseButtonEnd
        // A tall window keeps room for Close in every state, so the heading stays put between them.
        val singlePaneTopPadding = when {
            !short -> 72.dp
            textUnderClose -> 64.dp
            else -> 8.dp
        }

        IllustratedPanes(
            expanded = expanded,
            short = short,
            heading = {
                ConnectionHeading(
                    state = state,
                    style = headingStyle,
                )
            },
            details = {
                ConnectDetails(
                    state = state,
                    onPhoneClick = onPhoneClick,
                )
            },
            picture = picture.takeIf { hasPicture },
            footer = {
                ConnectFooter(
                    state = state,
                    expanded = expanded,
                    besidePicture = besidePicture,
                    onContinueClick = onContinueClick,
                    onSearchAgainClick = onSearchAgainClick,
                    onCheckCableClick = onCheckCableClick,
                    onAllowAgainClick = onAllowAgainClick,
                )
            },
            singlePaneTopPadding = singlePaneTopPadding,
        )
    }
}

private fun ConnectUiState.hasPicture(): Boolean {
    return when (this) {
        is ConnectUiState.Choose,
        is ConnectUiState.Declined,
        -> false

        ConnectUiState.Searching,
        ConnectUiState.NotFound,
        is ConnectUiState.Permission,
        is ConnectUiState.Confirm,
        is ConnectUiState.Reading,
        is ConnectUiState.AccessAgain,
        -> true
    }
}

@Composable
private fun ConnectionHeading(
    state: ConnectUiState,
    style: TextStyle,
    modifier: Modifier = Modifier,
) {
    val title = when (state) {
        ConnectUiState.Searching -> Res.string.connect_title
        ConnectUiState.NotFound -> Res.string.connect_notfound_title
        is ConnectUiState.Choose -> Res.string.connect_choose_title
        is ConnectUiState.Permission -> Res.string.connect_permission_title
        is ConnectUiState.Confirm -> Res.string.connect_confirm_title
        is ConnectUiState.Reading -> Res.string.connect_reading_title
        is ConnectUiState.AccessAgain -> Res.string.connect_again_title
        is ConnectUiState.Declined -> Res.string.p_access_title
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (state is ConnectUiState.Declined) {
            HexagonIcon(
                icon = UsbIcon,
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier
                    .size(DeclinedIconSize)
                    .testTag(DECLINED_ICON_TAG),
            )
        }

        Text(
            text = stringResource(title),
            modifier = Modifier
                .semantics { heading() },
            style = style,
        )
    }
}

@PreviewLightDark
@Composable
private fun ConnectContentSearchingPreview() {
    PreviewConnectContent(
        state = ConnectUiState.Searching,
    )
}

@PreviewLightDark
@Composable
private fun ConnectContentNotFoundPreview() {
    PreviewConnectContent(
        state = ConnectUiState.NotFound,
    )
}

@PreviewLightDark
@Composable
private fun ConnectContentChoosePreview() {
    PreviewConnectContent(
        state = ConnectUiState.Choose(
            phones = PreviewPhones,
            selected = PreviewPhones.first(),
        ),
    )
}

@PreviewLightDark
@Composable
private fun ConnectContentPermissionPreview() {
    PreviewConnectContent(
        state = PreviewPermission,
    )
}

@PreviewLightDark
@Composable
private fun ConnectContentDeclinedPreview() {
    PreviewConnectContent(
        state = ConnectUiState.Declined(
            request = PreviewPermission,
        ),
    )
}

@PreviewLightDark
@Composable
private fun ConnectContentConfirmPreview() {
    PreviewConnectContent(
        state = ConnectUiState.Confirm(
            phone = PreviewPhones.first(),
        ),
    )
}

@PreviewLightDark
@Composable
private fun ConnectContentReadingPreview() {
    PreviewConnectContent(
        state = ConnectUiState.Reading(
            phone = PreviewPhones.first(),
        ),
    )
}

@PreviewLightDark
@Composable
private fun ConnectContentAccessAgainPreview() {
    PreviewConnectContent(
        state = ConnectUiState.AccessAgain(
            request = PreviewPermission,
        ),
    )
}

@Composable
private fun PreviewConnectContent(
    state: ConnectUiState,
    modifier: Modifier = Modifier,
) {
    BackupPreviewTheme(
        modifier = modifier
            .size(PreviewWindowSize),
    ) {
        ConnectContent(
            state = state,
            expanded = false,
            short = false,
            onCloseClick = {},
            onPhoneClick = {},
            onContinueClick = {},
            onSearchAgainClick = {},
            onCheckCableClick = {},
            onAllowAgainClick = {},
        )
    }
}
