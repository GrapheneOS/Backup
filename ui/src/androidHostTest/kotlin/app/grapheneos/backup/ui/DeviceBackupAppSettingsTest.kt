package app.grapheneos.backup.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import app.grapheneos.backup.source.d2d.data.model.CategoryInventory
import app.grapheneos.backup.source.d2d.data.model.InventoryReadException
import app.grapheneos.backup.source.d2d.data.model.PhoneDisconnectedException
import app.grapheneos.backup.ui.choose.data.settingsInventory
import app.grapheneos.backup.ui.common.components.format.formatCount
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.cat_settings
import app.grapheneos.backup.ui.resources.cd_back
import app.grapheneos.backup.ui.resources.choose_count_settings_partial
import app.grapheneos.backup.ui.resources.connect_title
import app.grapheneos.backup.ui.resources.p_inventory_title
import app.grapheneos.backup.ui.resources.settings_appearance
import app.grapheneos.backup.ui.resources.settings_security_title
import kotlin.test.Test
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.receiveAsFlow
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
internal class DeviceBackupAppSettingsTest {
    @Test
    fun deviceBackupApp_categoryClicked_opensSettings() {
        val application = createApplication(
            connectionAttempts = listOf(acceptedPhoneEvents()),
            inventory = Channel<List<CategoryInventory>>().receiveAsFlow(),
        )

        runComposeUiTest {
            showApp(application = application)
            openCategory(title = Res.string.cat_settings)

            onNodeWithText(text = getString(Res.string.settings_security_title)).assertIsDisplayed()
        }

        application.close()
    }

    @Test
    fun deviceBackupApp_phoneDisconnectsOnSettings_searchesAgain() {
        val inventory = Channel<List<CategoryInventory>>()
        val application = createApplication(
            connectionAttempts = listOf(acceptedPhoneEvents(), noPhoneEvents()),
            inventory = inventory.receiveAsFlow(),
        )

        runComposeUiTest {
            showApp(application = application)
            openCategory(title = Res.string.cat_settings)

            inventory.close(cause = PhoneDisconnectedException())
            waitForIdle()

            onNode(isHeading() and hasText(text = getString(Res.string.connect_title)))
                .assertIsDisplayed()
        }

        application.close()
    }

    @Test
    fun deviceBackupApp_inventoryFailsOnSettings_showsChooseProblem() {
        val inventory = Channel<List<CategoryInventory>>()
        val application = createApplication(
            connectionAttempts = listOf(acceptedPhoneEvents()),
            inventory = inventory.receiveAsFlow(),
        )

        runComposeUiTest {
            showApp(application = application)
            openCategory(title = Res.string.cat_settings)

            inventory.close(cause = InventoryReadException())
            waitForIdle()

            onNode(isHeading() and hasText(text = getString(Res.string.p_inventory_title)))
                .assertIsDisplayed()
        }

        application.close()
    }

    @Test
    fun deviceBackupApp_groupOffOnSettings_showsPartialChoiceOnChoose() {
        val application = createApplication(
            connectionAttempts = listOf(acceptedPhoneEvents()),
            inventory = flowOf(listOf(settingsInventory)),
        )

        runComposeUiTest {
            val partialChoice = getString(
                Res.string.choose_count_settings_partial,
                formatCount(count = settingsInventory.groupBytes.size - 1),
                formatCount(count = settingsInventory.groupBytes.size),
            )

            showApp(application = application)
            openCategory(title = Res.string.cat_settings)
            onNodeWithText(text = getString(Res.string.settings_appearance)).performClick()
            onNodeWithContentDescription(label = getString(Res.string.cd_back)).performClick()
            waitForIdle()

            onNodeWithText(text = partialChoice)
                .performScrollTo()
                .assertIsDisplayed()
        }

        application.close()
    }
}
