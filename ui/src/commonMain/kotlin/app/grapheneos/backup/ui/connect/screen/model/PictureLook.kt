package app.grapheneos.backup.ui.connect.screen.model

import androidx.compose.runtime.Immutable
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.connect_picture_confirm
import app.grapheneos.backup.ui.resources.connect_picture_notfound
import app.grapheneos.backup.ui.resources.connect_picture_permission
import app.grapheneos.backup.ui.resources.connect_picture_searching
import app.grapheneos.backup.ui.resources.connect_picture_switching
import org.jetbrains.compose.resources.StringResource

@Immutable
internal data class PictureLook(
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

private val PermissionLook = SearchingLook.copy(
    receiverActive = true,
    senderActive = false,
    searching = false,
    description = Res.string.connect_picture_permission,
)

private val SwitchingLook = PermissionLook.copy(
    description = Res.string.connect_picture_switching,
)

private val ConfirmLook = SearchingLook.copy(
    searching = false,
    confirm = true,
    description = Res.string.connect_picture_confirm,
)

internal fun ConnectUiState.pictureLook(): PictureLook? {
    return when (this) {
        ConnectUiState.Searching -> SearchingLook
        ConnectUiState.NotFound -> NotFoundLook

        is ConnectUiState.Permission,
        is ConnectUiState.AccessAgain,
        -> PermissionLook

        is ConnectUiState.Switching -> SwitchingLook

        is ConnectUiState.Confirm -> ConfirmLook

        is ConnectUiState.Choose,
        is ConnectUiState.Declined,
        is ConnectUiState.Reading,
        -> null
    }
}
