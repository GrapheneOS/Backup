package org.grapheneos.backup.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runAndroidComposeUiTest
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertTrue
import org.grapheneos.backup.ui.resources.Res
import org.grapheneos.backup.ui.resources.action_skip
import org.grapheneos.backup.ui.resources.start_title_device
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

            val title = getString(Res.string.start_title_device)

            onNode(isHeading() and hasText(title)).assertIsDisplayed()
        }
    }

    @Test
    fun deviceBackupApp_skipClick_callsOnSkipClick() {
        var skipped = false

        runComposeUiTest {
            setContent {
                DeviceBackupApp(
                    onFinish = {},
                    onSkipClick = { skipped = true },
                )
            }

            onNodeWithText(getString(Res.string.action_skip)).performClick()

            assertTrue(actual = skipped)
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
