package org.grapheneos.backup.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import org.grapheneos.backup.ui.resources.Res
import org.grapheneos.backup.ui.resources.app_name
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
internal class BackupAppTest {
    @Test
    fun backupApp_started_showsStartScreen() {
        runComposeUiTest {
            setContent {
                BackupApp()
            }

            val appName = getString(Res.string.app_name)

            onNode(isHeading() and hasText(appName)).assertIsDisplayed()
        }
    }
}
