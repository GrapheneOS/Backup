package org.grapheneos.backup.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.v2.runAndroidComposeUiTest
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertTrue
import org.grapheneos.backup.ui.resources.Res
import org.grapheneos.backup.ui.resources.app_name
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
internal class DeviceBackupAppTest {
    @Test
    fun deviceBackupApp_started_showsStartScreen() {
        runComposeUiTest {
            setContent {
                DeviceBackupApp(
                    onFinish = {},
                )
            }

            val appName = getString(Res.string.app_name)

            onNode(isHeading() and hasText(appName)).assertIsDisplayed()
        }
    }

    @Test
    fun deviceBackupApp_backOnStart_closesApp() {
        runAndroidComposeUiTest<ComponentActivity> {
            setContent {
                DeviceBackupApp(
                    onFinish = {},
                )
            }

            runOnUiThread {
                activity!!.onBackPressedDispatcher.onBackPressed()
            }
            waitForIdle()

            assertTrue(actual = activity!!.isFinishing)
        }
    }
}
