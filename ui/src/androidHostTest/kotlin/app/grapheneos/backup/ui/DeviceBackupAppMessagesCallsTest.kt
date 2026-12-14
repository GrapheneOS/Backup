package app.grapheneos.backup.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runAndroidComposeUiTest
import androidx.compose.ui.test.v2.runComposeUiTest
import app.grapheneos.backup.source.d2d.data.model.CategoryInventory
import app.grapheneos.backup.source.d2d.data.model.InventoryReadException
import app.grapheneos.backup.source.d2d.data.model.PhoneConnectionEvent
import app.grapheneos.backup.source.d2d.data.model.PhoneDisconnectedException
import app.grapheneos.backup.ui.choose.data.messagesInventory
import app.grapheneos.backup.ui.common.components.format.formatCount
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.cat_messages_calls
import app.grapheneos.backup.ui.resources.cd_back
import app.grapheneos.backup.ui.resources.choose_count_sms
import app.grapheneos.backup.ui.resources.choose_title_device
import app.grapheneos.backup.ui.resources.connect_title
import app.grapheneos.backup.ui.resources.msgs_calls
import app.grapheneos.backup.ui.resources.msgs_whole_note
import app.grapheneos.backup.ui.resources.p_inventory_title
import app.grapheneos.backup.ui.resources.start_opt_another_phone
import app.grapheneos.backup.ui.resources.start_title_device
import kotlin.test.Test
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.receiveAsFlow
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
internal class DeviceBackupAppMessagesCallsTest {
    @Test
    fun deviceBackupApp_categoryClicked_opensMessagesCalls() {
        val application = createApplication(
            connectionAttempts = listOf(acceptedPhoneEvents()),
            inventory = Channel<List<CategoryInventory>>().receiveAsFlow(),
        )

        runComposeUiTest {
            showApp(application = application)
            openMessagesCalls()

            onNodeWithText(text = getString(Res.string.msgs_whole_note)).assertIsDisplayed()
        }

        application.close()
    }

    @Test
    fun deviceBackupApp_phoneDisconnectsOnMessagesCalls_searchesAgain() {
        val inventory = Channel<List<CategoryInventory>>()
        val application = createApplication(
            connectionAttempts = listOf(acceptedPhoneEvents(), noPhoneEvents()),
            inventory = inventory.receiveAsFlow(),
        )

        runComposeUiTest {
            showApp(application = application)
            openMessagesCalls()

            inventory.close(cause = PhoneDisconnectedException())
            waitForIdle()

            onNode(isHeading() and hasText(text = getString(Res.string.connect_title)))
                .assertIsDisplayed()
        }

        application.close()
    }

    @Test
    fun deviceBackupApp_backAfterDisconnectOnMessagesCalls_returnsToStart() {
        val inventory = Channel<List<CategoryInventory>>()
        val application = createApplication(
            connectionAttempts = listOf(acceptedPhoneEvents(), noPhoneEvents()),
            inventory = inventory.receiveAsFlow(),
        )

        runAndroidComposeUiTest<ComponentActivity> {
            showApp(application = application)
            openMessagesCalls()
            inventory.close(cause = PhoneDisconnectedException())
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
    fun deviceBackupApp_inventoryFailsOnMessagesCalls_showsChooseProblem() {
        val inventory = Channel<List<CategoryInventory>>()
        val application = createApplication(
            connectionAttempts = listOf(acceptedPhoneEvents()),
            inventory = inventory.receiveAsFlow(),
        )

        runComposeUiTest {
            showApp(application = application)
            openMessagesCalls()

            inventory.close(cause = InventoryReadException())
            waitForIdle()

            onNode(isHeading() and hasText(text = getString(Res.string.p_inventory_title)))
                .assertIsDisplayed()
        }

        application.close()
    }

    @Test
    fun deviceBackupApp_messagesCallsBackClickedTwice_returnsToChoose() {
        val application = createApplication(
            connectionAttempts = listOf(acceptedPhoneEvents()),
            inventory = Channel<List<CategoryInventory>>().receiveAsFlow(),
        )

        runComposeUiTest {
            showApp(application = application)
            openMessagesCalls()

            mainClock.autoAdvance = false
            onNodeWithContentDescription(label = getString(Res.string.cd_back))
                .performClick()
                .performClick()
            mainClock.autoAdvance = true
            waitForIdle()

            onNode(isHeading() and hasText(text = getString(Res.string.choose_title_device)))
                .assertIsDisplayed()
        }

        application.close()
    }

    @Test
    fun deviceBackupApp_callsOffOnMessagesCalls_keepsSmsOnlyOnChoose() {
        val application = createApplication(
            connectionAttempts = listOf(acceptedPhoneEvents()),
            inventory = flowOf(listOf(messagesInventory)),
        )

        runComposeUiTest {
            val smsOnly = getString(
                Res.string.choose_count_sms,
                formatCount(count = messagesInventory.smsCount),
            )

            showApp(application = application)
            openMessagesCalls()
            onNodeWithText(text = getString(Res.string.msgs_calls)).performClick()
            onNodeWithContentDescription(label = getString(Res.string.cd_back)).performClick()
            waitForIdle()

            onNodeWithText(text = smsOnly).assertIsDisplayed()
        }

        application.close()
    }

    private suspend fun ComposeUiTest.openMessagesCalls() {
        onNodeWithText(text = getString(Res.string.start_opt_another_phone)).performClick()
        waitForIdle()
        onNodeWithText(text = getString(Res.string.cat_messages_calls)).performClick()
        waitForIdle()
    }

    private fun acceptedPhoneEvents(): Flow<PhoneConnectionEvent> {
        return flowOf(
            PhoneConnectionEvent.Discovery(phones = listOf(otherPhone)),
            PhoneConnectionEvent.PermissionResult(id = otherPhone.id, granted = true),
            PhoneConnectionEvent.PhoneAccepted(id = otherPhone.id),
            PhoneConnectionEvent.InventoryReady(id = otherPhone.id),
        )
    }

    private fun noPhoneEvents(): Flow<PhoneConnectionEvent> {
        return flowOf(PhoneConnectionEvent.Discovery(phones = emptyList()))
    }
}
