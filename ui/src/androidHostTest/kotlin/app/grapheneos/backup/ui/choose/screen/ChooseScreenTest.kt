package app.grapheneos.backup.ui.choose.screen

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTopPositionInRootIsEqualTo
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.choose.screen.model.ChooseEffect
import app.grapheneos.backup.ui.navigation.expandedLayout
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.cat_contacts
import app.grapheneos.backup.ui.resources.choose_action_start
import app.grapheneos.backup.ui.resources.choose_title_device
import io.mockk.verify
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.flowOf
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-port")
internal class ChooseScreenTest {
    @Test
    fun title_shown_isHeading() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(initialUiState = everyCategoryCounting)

            setChooseScreen(screenModel = screenModel)

            val title = getString(Res.string.choose_title_device)

            onNode(isHeading() and hasText(title)).assertIsDisplayed()
        }
    }

    @Test
    fun title_compactWindow_leavesNoRoomForTopBar() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(initialUiState = everyCategoryCounted)

            setChooseScreen(screenModel = screenModel)

            onNode(isHeading()).assertTopPositionInRootIsEqualTo(expectedTop = 28.dp)
        }
    }

    @Test
    @Config(qualifiers = "w1280dp-h800dp-land")
    fun categories_tallExpandedWindow_sitBelowHeading() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(initialUiState = everyCategoryCounted)

            setChooseScreen(
                screenModel = screenModel,
                layout = expandedLayout,
            )

            val heading = onNodeWithText(getString(Res.string.choose_title_device))
                .getUnclippedBoundsInRoot()
            val contacts = onNodeWithText(getString(Res.string.cat_contacts))
                .getUnclippedBoundsInRoot()

            assertTrue(actual = contacts.top >= heading.bottom)
        }
    }

    @Test
    fun startButton_click_callsOnStartTransferClick() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(initialUiState = everyCategoryCounting)

            setChooseScreen(screenModel = screenModel)
            onNodeWithText(getString(Res.string.choose_action_start)).performClick()

            runOnIdle {
                verify(exactly = 1) { screenModel.onStartTransferClick() }
            }
        }
    }

    @Test
    fun startButton_everyCategoryOff_isDisabled() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(initialUiState = everyCategoryOff)

            setChooseScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.choose_action_start)).assertIsNotEnabled()
        }
    }

    @Test
    fun startButton_disconnected_isDisabled() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(
                initialUiState = everyCategoryCounted.copy(connected = false),
            )

            setChooseScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.choose_action_start)).assertIsNotEnabled()
        }
    }

    @Test
    fun startTransferEffect_sent_callsOnStartTransfer() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(
                initialUiState = everyCategoryCounting,
                effects = flowOf(ChooseEffect.StartTransfer),
            )
            var started = false

            setChooseScreen(
                screenModel = screenModel,
                onStartTransfer = { started = true },
            )

            runOnIdle {
                assertTrue(actual = started)
            }
        }
    }

    @Test
    fun phoneDisconnectedEffect_sent_callsOnPhoneDisconnect() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(
                initialUiState = everyCategoryCounting,
                effects = flowOf(ChooseEffect.PhoneDisconnected),
            )
            var disconnected = false

            setChooseScreen(
                screenModel = screenModel,
                onPhoneDisconnect = { disconnected = true },
            )

            runOnIdle {
                assertTrue(actual = disconnected)
            }
        }
    }
}
