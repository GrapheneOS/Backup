package app.grapheneos.backup.ui.connect.screen

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.source.d2d.data.model.PhoneId
import app.grapheneos.backup.source.d2d.data.model.SourcePhone
import app.grapheneos.backup.ui.common.components.IllustratedPanes
import app.grapheneos.backup.ui.common.components.ProblemIcon
import app.grapheneos.backup.ui.common.components.ProblemIconSize
import app.grapheneos.backup.ui.common.components.ReadingStatus
import app.grapheneos.backup.ui.common.components.ScreenFrame
import app.grapheneos.backup.ui.common.icons.UsbIcon
import app.grapheneos.backup.ui.connect.component.ConnectDetails
import app.grapheneos.backup.ui.connect.component.ConnectFooter
import app.grapheneos.backup.ui.connect.component.ConnectionPicture
import app.grapheneos.backup.ui.connect.screen.model.ConnectUiState
import app.grapheneos.backup.ui.connect.screen.model.TransferStage
import app.grapheneos.backup.ui.connect.screen.model.pictureLook
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import app.grapheneos.backup.ui.core.PreviewPhoneWindow
import app.grapheneos.backup.ui.navigation.WindowLayout
import app.grapheneos.backup.ui.navigation.WindowWidthClass
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.connect_again_title
import app.grapheneos.backup.ui.resources.connect_choose_title
import app.grapheneos.backup.ui.resources.connect_confirm_title
import app.grapheneos.backup.ui.resources.connect_notfound_title
import app.grapheneos.backup.ui.resources.connect_permission_title
import app.grapheneos.backup.ui.resources.connect_reading_hint
import app.grapheneos.backup.ui.resources.connect_reading_title
import app.grapheneos.backup.ui.resources.connect_title
import app.grapheneos.backup.ui.resources.p_access_title
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.stringResource

internal const val DECLINED_ICON_TAG = "declinedIcon"

private val ShortTextTopPadding = 8.dp

private val ShortTextPadding = PaddingValues(top = ShortTextTopPadding, bottom = 16.dp)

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

private val PreviewLayout = WindowLayout(
    widthClass = WindowWidthClass.Compact,
    short = false,
)

private val PreviewPermission = ConnectUiState.Permission(
    phone = PreviewPhones.first(),
    next = TransferStage.Confirm,
)

@Composable
internal fun ConnectContent(
    state: ConnectUiState,
    layout: WindowLayout,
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
        when (state) {
            is ConnectUiState.Reading -> {
                ReadingStatus(
                    title = Res.string.connect_reading_title,
                    hint = Res.string.connect_reading_hint,
                    compact = layout.isSmall(),
                )
            }

            else -> {
                ConnectionPanes(
                    state = state,
                    layout = layout,
                    onCloseClick = onCloseClick,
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
    layout: WindowLayout,
    onCloseClick: () -> Unit,
    onPhoneClick: (SourcePhone) -> Unit,
    onContinueClick: () -> Unit,
    onSearchAgainClick: () -> Unit,
    onCheckCableClick: () -> Unit,
    onAllowAgainClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val look = state.pictureLook()
    val besidePicture = look != null && layout.widthClass == WindowWidthClass.Expanded
    val picture = look?.let { pictureLook ->
        @Composable {
            ConnectionPicture(
                look = pictureLook,
            )
        }
    }
    val declinedIcon = @Composable {
        DeclinedIcon()
    }
    // Each step opens at its top.
    val scrollState = key(state::class) {
        rememberScrollState()
    }

    IllustratedPanes(
        layout = layout,
        contentPadding = layout.textPadding(besidePicture = besidePicture),
        scrollState = scrollState,
        heading = {
            ConnectionTitle(
                state = state,
                layout = layout,
                besidePicture = besidePicture,
            )
        },
        details = {
            // A small window keeps only Allow access again below, so the heading stays in view.
            ConnectDetails(
                state = state,
                declinedTextActions = layout.isSmall(),
                onPhoneClick = onPhoneClick,
                onCloseClick = onCloseClick,
                onCheckCableClick = onCheckCableClick,
            )
        },
        modifier = modifier,
        picture = picture,
        footer = {
            ConnectFooter(
                state = state,
                stretchActions = layout.widthClass == WindowWidthClass.Compact,
                smallActions = layout.short && !besidePicture,
                declinedTextActions = !layout.isSmall(),
                contentPadding = layout.footerPadding(besidePicture = besidePicture),
                onCloseClick = onCloseClick,
                onContinueClick = onContinueClick,
                onSearchAgainClick = onSearchAgainClick,
                onCheckCableClick = onCheckCableClick,
                onAllowAgainClick = onAllowAgainClick,
            )
        },
        // Large text in a short window drops the icon, then the pane margins, then the heading margin.
        shortTopPadding = ShortTextTopPadding,
        leadingHeight = ProblemIconSize,
        leading = when (state) {
            is ConnectUiState.Declined -> declinedIcon
            else -> null
        },
    )
}

private fun Typography.headingStyle(layout: WindowLayout, besidePicture: Boolean): TextStyle {
    return when {
        besidePicture -> headlineMediumEmphasized
        layout.isSmall() -> headlineSmallEmphasized
        else -> headlineLargeEmphasized
    }
}

// A window narrower and lower than a phone in landscape, such as one half of a split screen.
private fun WindowLayout.isSmall(): Boolean {
    return short && widthClass == WindowWidthClass.Compact
}

private fun WindowLayout.textPadding(besidePicture: Boolean): PaddingValues {
    return when {
        // A phone in landscape can't spare the room a tablet keeps above the heading.
        short -> ShortTextPadding
        besidePicture -> PaddingValues(top = 56.dp, bottom = 16.dp)
        widthClass == WindowWidthClass.Medium -> PaddingValues(top = 24.dp, bottom = 16.dp)
        else -> PaddingValues(top = 72.dp, bottom = 16.dp)
    }
}

private fun WindowLayout.footerPadding(besidePicture: Boolean): PaddingValues {
    return when {
        // TwoPanes keeps a margin under the pane, so the action ends level with the picture.
        besidePicture -> PaddingValues(top = 12.dp)
        // One pane in a short window shares its height between the heading and the actions.
        short -> PaddingValues(top = 4.dp, bottom = 8.dp)
        widthClass == WindowWidthClass.Medium -> PaddingValues(top = 12.dp, bottom = 24.dp)
        else -> PaddingValues(top = 12.dp, bottom = 28.dp)
    }
}

@Composable
private fun ConnectionTitle(
    state: ConnectUiState,
    layout: WindowLayout,
    besidePicture: Boolean,
    modifier: Modifier = Modifier,
) {
    val title = when (state) {
        ConnectUiState.Searching -> Res.string.connect_title
        ConnectUiState.NotFound -> Res.string.connect_notfound_title
        is ConnectUiState.Choose -> Res.string.connect_choose_title
        is ConnectUiState.Confirm -> Res.string.connect_confirm_title
        is ConnectUiState.Reading -> Res.string.connect_reading_title
        is ConnectUiState.AccessAgain -> Res.string.connect_again_title
        is ConnectUiState.Declined -> Res.string.p_access_title

        // The phone comes back as a new device, so the user may have to allow access once more.
        is ConnectUiState.Permission,
        is ConnectUiState.Switching,
        -> Res.string.connect_permission_title
    }

    Text(
        text = stringResource(title),
        modifier = modifier
            .semantics { heading() },
        style = MaterialTheme.typography.headingStyle(
            layout = layout,
            besidePicture = besidePicture,
        ),
    )
}

@Composable
private fun DeclinedIcon(
    modifier: Modifier = Modifier,
) {
    ProblemIcon(
        icon = UsbIcon,
        modifier = modifier
            .testTag(DECLINED_ICON_TAG),
    )
}

@PreviewPhoneWindow
@Composable
private fun ConnectContentSearchingPreview() {
    PreviewConnectContent(
        state = ConnectUiState.Searching,
    )
}

@PreviewPhoneWindow
@Composable
private fun ConnectContentNotFoundPreview() {
    PreviewConnectContent(
        state = ConnectUiState.NotFound,
    )
}

@PreviewPhoneWindow
@Composable
private fun ConnectContentChoosePreview() {
    PreviewConnectContent(
        state = ConnectUiState.Choose(
            phones = PreviewPhones,
            selected = PreviewPhones.first(),
        ),
    )
}

@PreviewPhoneWindow
@Composable
private fun ConnectContentPermissionPreview() {
    PreviewConnectContent(
        state = PreviewPermission,
    )
}

@PreviewPhoneWindow
@Composable
private fun ConnectContentSwitchingPreview() {
    PreviewConnectContent(
        state = ConnectUiState.Switching(
            request = PreviewPermission,
        ),
    )
}

@PreviewPhoneWindow
@Composable
private fun ConnectContentDeclinedPreview() {
    PreviewConnectContent(
        state = ConnectUiState.Declined(
            request = PreviewPermission,
        ),
    )
}

@PreviewPhoneWindow
@Composable
private fun ConnectContentConfirmPreview() {
    PreviewConnectContent(
        state = ConnectUiState.Confirm(
            phone = PreviewPhones.first(),
        ),
    )
}

@PreviewPhoneWindow
@Composable
private fun ConnectContentReadingPreview() {
    PreviewConnectContent(
        state = ConnectUiState.Reading(
            phone = PreviewPhones.first(),
        ),
    )
}

@PreviewPhoneWindow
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
        modifier = modifier,
    ) {
        ConnectContent(
            state = state,
            layout = PreviewLayout,
            onCloseClick = {},
            onPhoneClick = {},
            onContinueClick = {},
            onSearchAgainClick = {},
            onCheckCableClick = {},
            onAllowAgainClick = {},
        )
    }
}
