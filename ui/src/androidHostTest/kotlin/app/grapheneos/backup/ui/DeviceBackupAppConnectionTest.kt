package app.grapheneos.backup.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runAndroidComposeUiTest
import androidx.compose.ui.test.v2.runComposeUiTest
import app.grapheneos.backup.source.d2d.data.model.CategoryInventory
import app.grapheneos.backup.source.d2d.data.model.PhoneConnectionEvent
import app.grapheneos.backup.source.d2d.data.model.PhoneDisconnectedException
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.action_close
import app.grapheneos.backup.ui.resources.choose_title_device
import app.grapheneos.backup.ui.resources.connect_permission_title
import app.grapheneos.backup.ui.resources.connect_title
import app.grapheneos.backup.ui.resources.start_opt_another_phone
import app.grapheneos.backup.ui.resources.start_title_device
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.receiveAsFlow
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
internal class DeviceBackupAppConnectionTest {
    @Test
    fun deviceBackupApp_phoneDisconnectsWhileConnectLeaves_searchesAgain() {
        val connectionEvents = Channel<PhoneConnectionEvent>(Channel.UNLIMITED)
        val inventory = Channel<List<CategoryInventory>>()
        val application = createApplication(
            connectionAttempts = listOf(
                connectionEvents.receiveAsFlow(),
                flowOf(PhoneConnectionEvent.Discovery(phones = emptyList())),
            ),
            inventory = inventory.receiveAsFlow(),
        )

        runComposeUiTest {
            val chooseTitle = getString(Res.string.choose_title_device)

            showApp(application = application)
            onNodeWithText(text = getString(Res.string.start_opt_another_phone)).performClick()
            connectionEvents.trySend(PhoneConnectionEvent.Discovery(phones = listOf(otherPhone)))
            connectionEvents.trySend(
                PhoneConnectionEvent.PermissionResult(id = otherPhone.id, granted = true),
            )
            connectionEvents.trySend(PhoneConnectionEvent.PhoneAccepted(id = otherPhone.id))
            waitForIdle()

            // The phone disconnects while Connect still animates out.
            mainClock.autoAdvance = false
            connectionEvents.trySend(PhoneConnectionEvent.InventoryReady(id = otherPhone.id))
            mainClock.advanceTimeUntil {
                onAllNodes(isHeading() and hasText(text = chooseTitle)).fetchSemanticsNodes()
                    .isNotEmpty()
            }
            inventory.close(cause = PhoneDisconnectedException())
            mainClock.autoAdvance = true
            waitForIdle()

            onNode(isHeading() and hasText(text = getString(Res.string.connect_title)))
                .assertIsDisplayed()
        }

        application.close()
    }

    @Test
    fun deviceBackupApp_anotherPhoneClickedTwice_opensConnectOnce() {
        val application = createApplication(
            connectionAttempts = listOf(
                flowOf(PhoneConnectionEvent.Discovery(phones = emptyList())),
            ),
            inventory = emptyFlow(),
        )

        runAndroidComposeUiTest<ComponentActivity> {
            showApp(application = application)
            mainClock.autoAdvance = false
            onNodeWithText(text = getString(Res.string.start_opt_another_phone))
                .performClick()
                .performClick()
            mainClock.autoAdvance = true
            waitForIdle()
            runOnUiThread {
                activity!!.onBackPressedDispatcher.onBackPressed()
            }
            waitForIdle()

            onNode(isHeading() and hasText(text = getString(Res.string.start_title_device)))
                .assertIsDisplayed()
        }

        application.close()
    }

    @Test
    fun deviceBackupApp_connectCloseClickedTwice_keepsAppOpen() {
        val application = createApplication(
            connectionAttempts = listOf(
                flowOf(
                    PhoneConnectionEvent.Discovery(phones = listOf(otherPhone)),
                    PhoneConnectionEvent.PermissionResult(id = otherPhone.id, granted = false),
                ),
            ),
            inventory = emptyFlow(),
        )

        runComposeUiTest {
            var finished = false

            showApp(
                application = application,
                onFinish = { finished = true },
            )
            onNodeWithText(text = getString(Res.string.start_opt_another_phone)).performClick()
            waitForIdle()

            mainClock.autoAdvance = false
            onNodeWithText(text = getString(Res.string.action_close))
                .performClick()
                .performClick()
            mainClock.autoAdvance = true
            waitForIdle()

            assertFalse(actual = finished)
        }

        application.close()
    }

    @Test
    fun deviceBackupApp_activityRecreatedWhileConnecting_keepsAttempt() {
        val application = createApplication(
            connectionAttempts = listOf(
                flowOf(PhoneConnectionEvent.Discovery(phones = listOf(otherPhone))),
                flowOf(PhoneConnectionEvent.Discovery(phones = emptyList())),
            ),
            inventory = emptyFlow(),
        )

        runAndroidComposeUiTest<ComponentActivity> {
            showApp(application = application)
            onNodeWithText(text = getString(Res.string.start_opt_another_phone)).performClick()
            waitForIdle()

            runOnUiThread {
                activity!!.recreate()
            }
            waitForIdle()
            showApp(application = application)

            onNode(isHeading() and hasText(text = getString(Res.string.connect_permission_title)))
                .assertIsDisplayed()
        }

        application.close()
    }
}
