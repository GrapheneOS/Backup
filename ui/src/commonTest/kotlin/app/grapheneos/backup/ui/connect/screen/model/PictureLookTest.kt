package app.grapheneos.backup.ui.connect.screen.model

import app.grapheneos.backup.ui.connect.screen.firstPhone
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.collections.immutable.persistentListOf

internal class PictureLookTest {
    private val permission = ConnectUiState.Permission(
        phone = firstPhone,
        next = TransferStage.Confirm,
    )

    @Test
    fun pictureLook_searching_showsPicture() {
        assertNotNull(actual = ConnectUiState.Searching.pictureLook())
    }

    @Test
    fun pictureLook_switching_showsPicture() {
        assertNotNull(actual = ConnectUiState.Switching(request = permission).pictureLook())
    }

    @Test
    fun pictureLook_choose_showsNoPicture() {
        val state = ConnectUiState.Choose(
            phones = persistentListOf(firstPhone),
            selected = firstPhone,
        )

        assertNull(actual = state.pictureLook())
    }

    @Test
    fun pictureLook_declined_showsNoPicture() {
        assertNull(actual = ConnectUiState.Declined(request = permission).pictureLook())
    }

    @Test
    fun pictureLook_reading_showsNoPicture() {
        assertNull(actual = ConnectUiState.Reading(phone = firstPhone).pictureLook())
    }
}
