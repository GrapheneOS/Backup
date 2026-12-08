package app.grapheneos.backup.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.v2.runComposeUiTest
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.app_name
import kotlin.test.Test
import kotlinx.coroutines.test.TestResult
import org.jetbrains.compose.resources.getString

internal class WebBackupAppTest {
    @Test
    fun webBackupApp_started_showsStartScreen(): TestResult {
        return runComposeUiTest {
            setContent {
                WebBackupApp()
            }

            val appName = getString(Res.string.app_name)

            onNode(isHeading() and hasText(appName)).assertIsDisplayed()
        }
    }
}
