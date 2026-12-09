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
import app.grapheneos.backup.ui.resources.label_old_phone
import app.grapheneos.backup.ui.resources.label_this_device
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private val CableWidth = 84.dp

@Composable
internal fun ConnectionPicture(
    state: ConnectUiState,
    modifier: Modifier = Modifier,
) {
    val receiverActive = when (state) {
        is ConnectUiState.Permission,
        is ConnectUiState.AccessAgain,
        is ConnectUiState.Declined,
        -> true

        else -> false
    }
    val senderActive = when (state) {
        ConnectUiState.NotFound,
        is ConnectUiState.Permission,
        is ConnectUiState.AccessAgain,
        is ConnectUiState.Declined,
        -> false

        else -> true
    }
    val searching = when (state) {
        ConnectUiState.Searching,
        ConnectUiState.NotFound,
        -> true

        else -> false
    }
    val description = stringResource(state.pictureDescription())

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
                active = receiverActive,
            )
            IllustratedCable(
                dashed = searching,
                failed = state == ConnectUiState.NotFound,
                modifier = Modifier
                    .weight(
                        weight = 1f,
                        fill = false,
                    )
                    .width(CableWidth)
                    .padding(start = 12.dp, end = 12.dp, bottom = 24.dp),
            )
            IllustratedPhone(
                label = stringResource(Res.string.label_old_phone),
                active = senderActive,
                confirm = state is ConnectUiState.Connected,
            )
        }
    }
}

private fun ConnectUiState.pictureDescription(): StringResource {
    return when (this) {
        ConnectUiState.Searching,
        is ConnectUiState.Choose,
        -> Res.string.connect_picture_searching

        ConnectUiState.NotFound -> Res.string.connect_picture_notfound

        is ConnectUiState.Permission,
        is ConnectUiState.AccessAgain,
        is ConnectUiState.Declined,
        -> Res.string.connect_picture_permission

        is ConnectUiState.Connected -> Res.string.connect_picture_confirm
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
