package app.grapheneos.backup.ui.connect.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.common.components.IllustratedCable
import app.grapheneos.backup.ui.common.components.IllustratedPhone
import app.grapheneos.backup.ui.common.components.Pane
import app.grapheneos.backup.ui.connect.screen.model.ConnectUiState
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.connect_picture_confirm
import app.grapheneos.backup.ui.resources.connect_picture_notfound
import app.grapheneos.backup.ui.resources.connect_picture_permission
import app.grapheneos.backup.ui.resources.connect_picture_searching
import app.grapheneos.backup.ui.resources.label_other_phone
import app.grapheneos.backup.ui.resources.label_this_device
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private val CableWidth = 84.dp

@Composable
internal fun ConnectionPicture(
    state: ConnectUiState,
    modifier: Modifier = Modifier,
) {
    val look = state.pictureLook()
    val description = stringResource(look.description)

    Pane(
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier
                .padding(24.dp)
                .clearAndSetSemantics {
                    contentDescription = description
                    role = Role.Image
                },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            IllustratedPhone(
                label = stringResource(Res.string.label_this_device),
                active = look.receiverActive,
            )
            IllustratedCable(
                dashed = look.searching,
                failed = look.failed,
                modifier = Modifier
                    .weight(
                        weight = 1f,
                        fill = false,
                    )
                    .width(CableWidth)
                    .padding(start = 12.dp, end = 12.dp, bottom = 24.dp),
            )
            IllustratedPhone(
                label = stringResource(Res.string.label_other_phone),
                active = look.senderActive,
                confirm = look.confirm,
            )
        }
    }
}

private data class PictureLook(
    val receiverActive: Boolean,
    val senderActive: Boolean,
    val searching: Boolean,
    val failed: Boolean,
    val confirm: Boolean,
    val description: StringResource,
)

private val SearchingLook = PictureLook(
    receiverActive = false,
    senderActive = true,
    searching = true,
    failed = false,
    confirm = false,
    description = Res.string.connect_picture_searching,
)

private val NotFoundLook = SearchingLook.copy(
    senderActive = false,
    failed = true,
    description = Res.string.connect_picture_notfound,
)

private val ChooseLook = SearchingLook.copy(
    searching = false,
)

private val PermissionLook = ChooseLook.copy(
    receiverActive = true,
    senderActive = false,
    description = Res.string.connect_picture_permission,
)

private val ConfirmLook = ChooseLook.copy(
    confirm = true,
    description = Res.string.connect_picture_confirm,
)

private fun ConnectUiState.pictureLook(): PictureLook {
    return when (this) {
        ConnectUiState.Searching -> SearchingLook
        ConnectUiState.NotFound -> NotFoundLook
        is ConnectUiState.Choose -> ChooseLook

        is ConnectUiState.Permission,
        is ConnectUiState.AccessAgain,
        is ConnectUiState.Declined,
        -> PermissionLook

        is ConnectUiState.Confirm,
        is ConnectUiState.Reading,
        -> ConfirmLook
    }
}

@PreviewLightDark
@Composable
private fun ConnectionPicturePreview() {
    BackupPreviewTheme {
        ConnectionPicture(
            state = ConnectUiState.Searching,
            modifier = Modifier
                .padding(24.dp),
        )
    }
}
