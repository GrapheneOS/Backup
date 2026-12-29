package app.grapheneos.backup.ui.choose.navigation

import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.ui.choose.data.model.FolderCategory
import app.grapheneos.backup.ui.choose.data.sampleConnectionId
import app.grapheneos.backup.ui.choose.folders.navigation.FoldersNavKey
import app.grapheneos.backup.ui.choose.messages.navigation.MessagesCallsNavKey
import app.grapheneos.backup.ui.choose.settings.navigation.SettingsNavKey
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

internal class DataCategoryNavKeyTest {
    @Test
    fun navKey_messagesCalls_opensMessagesCallsForConnection() {
        val navKey = DataCategory.MESSAGES_CALLS.navKey(connectionId = sampleConnectionId)

        assertEquals(
            expected = MessagesCallsNavKey(connectionId = sampleConnectionId),
            actual = navKey,
        )
    }

    @Test
    fun navKey_settings_opensSettingsForConnection() {
        val navKey = DataCategory.SETTINGS.navKey(connectionId = sampleConnectionId)

        assertEquals(
            expected = SettingsNavKey(connectionId = sampleConnectionId),
            actual = navKey,
        )
    }

    @Test
    fun navKey_photos_opensPhotoFoldersForConnection() {
        val navKey = DataCategory.PHOTOS.navKey(connectionId = sampleConnectionId)

        assertEquals(
            expected = FoldersNavKey(
                connectionId = sampleConnectionId,
                category = FolderCategory.PHOTOS,
            ),
            actual = navKey,
        )
    }

    @Test
    fun navKey_files_opensFileFoldersForConnection() {
        val navKey = DataCategory.FILES.navKey(connectionId = sampleConnectionId)

        assertEquals(
            expected = FoldersNavKey(
                connectionId = sampleConnectionId,
                category = FolderCategory.FILES,
            ),
            actual = navKey,
        )
    }

    @Test
    fun navKey_contacts_opensNothing() {
        val navKey = DataCategory.CONTACTS.navKey(connectionId = sampleConnectionId)

        assertNull(actual = navKey)
    }
}
