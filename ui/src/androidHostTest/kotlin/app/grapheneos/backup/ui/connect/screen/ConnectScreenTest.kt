package app.grapheneos.backup.ui.connect.screen

import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import app.grapheneos.backup.ui.connect.screen.model.ConnectEffect
import app.grapheneos.backup.ui.connect.screen.model.ConnectUiState
import app.grapheneos.backup.ui.navigation.expandedLayout
import app.grapheneos.backup.ui.navigation.mediumLayout
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.action_continue
import app.grapheneos.backup.ui.resources.connect_action_search_again
import app.grapheneos.backup.ui.resources.connect_picture_searching
import app.grapheneos.backup.ui.resources.connect_reading_title
import app.grapheneos.backup.ui.resources.connect_title
import io.mockk.verify
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.flowOf
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w1280dp-h800dp-land")
internal class ConnectScreenTest {
    @Test
    fun picture_expandedLayout_sitsBesideHeading() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = ConnectUiState.Searching)

            setConnectScreen(
                screenModel = screenModel,
                layout = expandedLayout,
            )

            val heading = onNodeWithText(getString(Res.string.connect_title))
                .getUnclippedBoundsInRoot()
            val picture = onNodeWithContentDescription(
                label = getString(Res.string.connect_picture_searching),
            ).getUnclippedBoundsInRoot()

            assertTrue(actual = picture.right <= heading.left)
        }
    }

    @Test
    @Config(qualifiers = "w800dp-h1280dp-port")
    fun picture_mediumLayout_sitsBelowHeading() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = ConnectUiState.Searching)

            setConnectScreen(
                screenModel = screenModel,
                layout = mediumLayout,
            )

            val heading = onNodeWithText(getString(Res.string.connect_title))
                .getUnclippedBoundsInRoot()
            val picture = onNodeWithContentDescription(
                label = getString(Res.string.connect_picture_searching),
            ).getUnclippedBoundsInRoot()

            assertTrue(actual = picture.top >= heading.bottom)
        }
    }

    @Test
    fun searchAgainButton_phoneNotFound_callsOnSearchAgainClick() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = ConnectUiState.NotFound)

            setConnectScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.connect_action_search_again)).performClick()

            runOnIdle {
                verify(exactly = 1) { screenModel.onSearchAgainClick() }
            }
        }
    }

    @Test
    fun phoneOption_selectedPhone_isSelected() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = choosing)

            setConnectScreen(screenModel = screenModel)

            onNodeWithText(firstPhone.name!!).assertIsSelected()
        }
    }

    @Test
    fun phoneOption_otherPhone_isNotSelected() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = choosing)

            setConnectScreen(screenModel = screenModel)

            onNodeWithText(secondPhone.name!!).assertIsNotSelected()
        }
    }

    @Test
    fun phoneOption_choose_isRadioButton() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = choosing)

            setConnectScreen(screenModel = screenModel)

            onNodeWithText(firstPhone.name!!).assert(
                matcher = SemanticsMatcher.expectValue(
                    key = SemanticsProperties.Role,
                    expectedValue = Role.RadioButton,
                ),
            )
        }
    }

    @Test
    fun phoneOption_click_callsOnPhoneClick() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = choosing)

            setConnectScreen(screenModel = screenModel)

            onNodeWithText(secondPhone.name!!).performClick()

            runOnIdle {
                verify(exactly = 1) { screenModel.onPhoneClick(phone = secondPhone) }
            }
        }
    }

    @Test
    fun continueButton_choose_callsOnContinueClick() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = choosing)

            setConnectScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.action_continue)).performClick()

            runOnIdle {
                verify(exactly = 1) { screenModel.onContinueClick() }
            }
        }
    }

    @Test
    fun readingTitle_connectedReading_isPoliteHeading() {
        runComposeUiTest {
            val screenModel = createConnectScreenModel(initialUiState = reading)

            setConnectScreen(screenModel = screenModel)

            val title = getString(Res.string.connect_reading_title)

            onNode(
                matcher = isHeading() and hasText(text = title),
            ).assert(
                matcher = SemanticsMatcher.expectValue(
                    key = SemanticsProperties.LiveRegion,
                    expectedValue = LiveRegionMode.Polite,
                ),
            )
        }
    }

    @Test
    fun inventoryReadyEffect_received_callsOnInventoryReady() {
        var inventoryReady = false

        runComposeUiTest {
            val screenModel = createConnectScreenModel(
                initialUiState = reading,
                effects = flowOf(ConnectEffect.InventoryReady),
            )

            setConnectScreen(
                screenModel = screenModel,
                onInventoryReady = { inventoryReady = true },
            )

            runOnIdle {
                assertTrue(actual = inventoryReady)
            }
        }
    }
}
