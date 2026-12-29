package app.grapheneos.backup.ui.choose.settings.screen

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import app.grapheneos.backup.ui.choose.category.screen.model.CategoryEffect
import app.grapheneos.backup.ui.choose.settings.screen.model.SettingsUiState
import app.grapheneos.backup.ui.navigation.shortExpandedLayout
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.cat_settings
import app.grapheneos.backup.ui.resources.cd_back
import app.grapheneos.backup.ui.resources.settings_nothing_supported
import app.grapheneos.backup.ui.resources.settings_security_body
import app.grapheneos.backup.ui.resources.settings_security_title
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.flowOf
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-port")
internal class SettingsScreenTest {
    @Test
    fun title_shown_isHeading() {
        runComposeUiTest {
            val screenModel = createSettingsScreenModel(initialUiState = everyGroupChecked)

            setSettingsScreen(screenModel = screenModel)

            onNode(isHeading() and hasText(text = getString(Res.string.cat_settings)))
                .assertIsDisplayed()
        }
    }

    @Test
    fun securityNote_groupsShown_saysSecurityStays() {
        runComposeUiTest {
            val screenModel = createSettingsScreenModel(initialUiState = everyGroupChecked)

            setSettingsScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.settings_security_title)).assertIsDisplayed()
            onNodeWithText(getString(Res.string.settings_security_body)).assertIsDisplayed()
        }
    }

    @Test
    @Config(qualifiers = "w880dp-h412dp-land")
    fun securityNote_shortWindow_scrollsIntoView() {
        runComposeUiTest {
            val screenModel = createSettingsScreenModel(initialUiState = everyGroupChecked)

            setSettingsScreen(
                screenModel = screenModel,
                layout = shortExpandedLayout,
            )

            onNodeWithText(getString(Res.string.settings_security_body))
                .performScrollTo()
                .assertIsDisplayed()
        }
    }

    @Test
    fun nothingSupported_shown_saysNothingCanBeCopied() {
        runComposeUiTest {
            val screenModel = createSettingsScreenModel(
                initialUiState = SettingsUiState.NothingSupported,
            )

            setSettingsScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.settings_nothing_supported)).assertIsDisplayed()
        }
    }

    @Test
    fun backButton_click_callsOnBackClick() {
        runComposeUiTest {
            val screenModel = createSettingsScreenModel(initialUiState = everyGroupChecked)
            var backClicked = false

            setSettingsScreen(
                screenModel = screenModel,
                onBackClick = { backClicked = true },
            )
            onNodeWithContentDescription(getString(Res.string.cd_back)).performClick()

            runOnIdle {
                assertTrue(actual = backClicked)
            }
        }
    }

    @Test
    fun phoneDisconnectedEffect_sent_callsOnPhoneDisconnect() {
        runComposeUiTest {
            val screenModel = createSettingsScreenModel(
                initialUiState = everyGroupChecked,
                effects = flowOf(CategoryEffect.PhoneDisconnected),
            )
            var disconnected = false

            setSettingsScreen(
                screenModel = screenModel,
                onPhoneDisconnect = { disconnected = true },
            )

            runOnIdle {
                assertTrue(actual = disconnected)
            }
        }
    }

    @Test
    fun inventoryFailedEffect_sent_callsOnInventoryFail() {
        runComposeUiTest {
            val screenModel = createSettingsScreenModel(
                initialUiState = everyGroupChecked,
                effects = flowOf(CategoryEffect.InventoryFailed),
            )
            var failed = false

            setSettingsScreen(
                screenModel = screenModel,
                onInventoryFail = { failed = true },
            )

            runOnIdle {
                assertTrue(actual = failed)
            }
        }
    }
}
