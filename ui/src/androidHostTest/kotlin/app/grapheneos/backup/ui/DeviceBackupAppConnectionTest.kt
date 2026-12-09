package app.grapheneos.backup.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runAndroidComposeUiTest
import androidx.compose.ui.test.v2.runComposeUiTest
import app.grapheneos.backup.source.d2d.data.InventorySource
import app.grapheneos.backup.source.d2d.data.PhoneConnectionSource
import app.grapheneos.backup.source.d2d.data.model.CategoryInventory
import app.grapheneos.backup.source.d2d.data.model.PhoneConnectionEvent
import app.grapheneos.backup.source.d2d.data.model.PhoneDisconnectedException
import app.grapheneos.backup.source.d2d.data.model.PhoneId
import app.grapheneos.backup.source.d2d.data.model.SourcePhone
import app.grapheneos.backup.ui.choose.data.FreeSpaceSource
import app.grapheneos.backup.ui.di.deviceUiModule
import app.grapheneos.backup.ui.di.uiModule
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.choose_title_device
import app.grapheneos.backup.ui.resources.connect_permission_title
import app.grapheneos.backup.ui.resources.connect_title
import app.grapheneos.backup.ui.resources.start_opt_another_phone
import app.grapheneos.backup.ui.resources.start_title_device
import io.mockk.every
import io.mockk.mockk
import kotlin.test.Test
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.receiveAsFlow
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.koin.compose.KoinIsolatedContext
import org.koin.core.KoinApplication
import org.koin.dsl.koinApplication
import org.koin.dsl.module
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

private val otherPhone = SourcePhone(id = PhoneId(value = "1"), name = "Other phone")

private fun ComposeUiTest.showApp(application: KoinApplication) {
    setContent {
        KoinIsolatedContext(
            context = application,
        ) {
            DeviceBackupApp(
                onFinish = {},
            )
        }
    }
}

private fun createApplication(
    connectionAttempts: List<Flow<PhoneConnectionEvent>>,
    inventory: Flow<List<CategoryInventory>>,
): KoinApplication {
    val phoneConnectionSource = mockk<PhoneConnectionSource>(relaxUnitFun = true) {
        every { observeEvents() } returnsMany connectionAttempts
    }
    val inventorySource = mockk<InventorySource> {
        every { observeInventory() } returns inventory
    }
    val freeSpaceSource = mockk<FreeSpaceSource> {
        every { observeFreeSpace() } returns emptyFlow()
    }

    return koinApplication {
        modules(
            modules = listOf(
                uiModule,
                deviceUiModule,
                module {
                    single<PhoneConnectionSource> { phoneConnectionSource }

                    single<InventorySource> { inventorySource }

                    single<FreeSpaceSource> { freeSpaceSource }
                },
            ),
        )
    }
}
