package app.grapheneos.backup.source.d2d.data.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

internal class FolderPathTest {
    @Test
    fun folderPath_nestedFolder_keepsItsValue() {
        assertEquals(expected = "DCIM/Camera", actual = FolderPath(value = "DCIM/Camera").value)
    }

    @Test
    fun folderPath_dotsInsideName_isAccepted() {
        assertEquals(expected = "Music/..mixes", actual = FolderPath(value = "Music/..mixes").value)
    }

    @Test
    fun name_nestedFolder_isLastSegment() {
        assertEquals(expected = "Camera", actual = FolderPath(value = "DCIM/Camera").name)
    }

    @Test
    fun name_topLevelFolder_isWholePath() {
        assertEquals(expected = "Download", actual = FolderPath(value = "Download").name)
    }

    @Test
    fun folderPath_parentSegment_isRejected() {
        assertFailsWith<IllegalArgumentException> {
            FolderPath(value = "DCIM/../../data")
        }
    }

    @Test
    fun folderPath_currentFolderSegment_isRejected() {
        assertFailsWith<IllegalArgumentException> {
            FolderPath(value = "./DCIM")
        }
    }

    @Test
    fun folderPath_leadingSlash_isRejected() {
        assertFailsWith<IllegalArgumentException> {
            FolderPath(value = "/data")
        }
    }

    @Test
    fun folderPath_trailingSlash_isRejected() {
        assertFailsWith<IllegalArgumentException> {
            FolderPath(value = "DCIM/Camera/")
        }
    }

    @Test
    fun folderPath_empty_isRejected() {
        assertFailsWith<IllegalArgumentException> {
            FolderPath(value = "")
        }
    }
}
