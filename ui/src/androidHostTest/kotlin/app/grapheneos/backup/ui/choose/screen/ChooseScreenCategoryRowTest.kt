package app.grapheneos.backup.ui.choose.screen

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performCustomAccessibilityActionWithLabel
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.ui.choose.component.SWITCH_DIVIDER_TAG
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.action_turn_off
import app.grapheneos.backup.ui.resources.action_turn_on
import app.grapheneos.backup.ui.resources.cat_contacts
import app.grapheneos.backup.ui.resources.cd_state_off
import app.grapheneos.backup.ui.resources.cd_state_on
import io.mockk.verify
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private val SwitchCenterEndOffset = 40.dp

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-port")
internal class ChooseScreenCategoryRowTest {
    @Test
    fun categoryRow_click_callsOnCategoryClick() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(initialUiState = everyCategoryCounting)
            val clicked = mutableListOf<DataCategory>()

            setChooseScreen(
                screenModel = screenModel,
                onCategoryClick = { category -> clicked += category },
            )
            onNodeWithText(getString(Res.string.cat_contacts)).performClick()

            runOnIdle {
                assertEquals(expected = listOf(DataCategory.CONTACTS), actual = clicked)
            }
        }
    }

    @Test
    fun categoryRow_click_leavesSwitchAlone() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(initialUiState = everyCategoryCounting)

            setChooseScreen(screenModel = screenModel)
            onNodeWithText(getString(Res.string.cat_contacts)).performClick()

            runOnIdle {
                verify(exactly = 0) {
                    screenModel.onCategoryCheckedChange(category = any(), checked = any())
                }
            }
        }
    }

    @Test
    fun categorySwitch_click_callsOnCategoryCheckedChange() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(initialUiState = everyCategoryCounting)

            setChooseScreen(screenModel = screenModel)
            onNodeWithText(getString(Res.string.cat_contacts)).clickSwitch()

            runOnIdle {
                verify(exactly = 1) {
                    screenModel.onCategoryCheckedChange(
                        category = DataCategory.CONTACTS,
                        checked = false,
                    )
                }
            }
        }
    }

    @Test
    fun categorySwitch_click_leavesCategoryClosed() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(initialUiState = everyCategoryCounting)
            val clicked = mutableListOf<DataCategory>()

            setChooseScreen(
                screenModel = screenModel,
                onCategoryClick = { category -> clicked += category },
            )
            onNodeWithText(getString(Res.string.cat_contacts)).clickSwitch()

            runOnIdle {
                assertTrue(actual = clicked.isEmpty())
            }
        }
    }

    @Test
    fun categoryRow_switchedOn_readsOn() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(initialUiState = everyCategoryCounting)

            setChooseScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.cat_contacts)).assert(
                SemanticsMatcher.expectValue(
                    key = SemanticsProperties.StateDescription,
                    expectedValue = getString(Res.string.cd_state_on),
                ),
            )
        }
    }

    @Test
    fun categoryRow_switchedOff_readsOff() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(initialUiState = everyCategoryOff)

            setChooseScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.cat_contacts)).assert(
                SemanticsMatcher.expectValue(
                    key = SemanticsProperties.StateDescription,
                    expectedValue = getString(Res.string.cd_state_off),
                ),
            )
        }
    }

    @Test
    fun switchDivider_defaultFont_isInEveryRow() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(initialUiState = everyCategoryCounting)

            setChooseScreen(screenModel = screenModel)

            onAllNodesWithTag(testTag = SWITCH_DIVIDER_TAG, useUnmergedTree = true)
                .assertCountEquals(expectedSize = DataCategory.entries.size)
        }
    }

    @Test
    @Config(fontScale = 1.5f)
    fun switchDivider_largeFont_leavesItsRoomToTheText() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(initialUiState = everyCategoryCounting)

            setChooseScreen(screenModel = screenModel)

            onAllNodesWithTag(testTag = SWITCH_DIVIDER_TAG, useUnmergedTree = true)
                .assertCountEquals(expectedSize = 0)
        }
    }

    @Test
    fun categorySwitch_shown_isNoSeparateAccessibilityNode() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(initialUiState = everyCategoryCounting)

            setChooseScreen(screenModel = screenModel)

            onNode(isToggleable()).assertDoesNotExist()
        }
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun categoryRow_turnOffAction_callsOnCategoryCheckedChange() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(initialUiState = everyCategoryCounting)

            setChooseScreen(screenModel = screenModel)
            onNodeWithText(getString(Res.string.cat_contacts))
                .performCustomAccessibilityActionWithLabel(getString(Res.string.action_turn_off))

            runOnIdle {
                verify(exactly = 1) {
                    screenModel.onCategoryCheckedChange(
                        category = DataCategory.CONTACTS,
                        checked = false,
                    )
                }
            }
        }
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun categoryRow_turnOnAction_callsOnCategoryCheckedChange() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(initialUiState = everyCategoryOff)

            setChooseScreen(screenModel = screenModel)
            onNodeWithText(getString(Res.string.cat_contacts))
                .performCustomAccessibilityActionWithLabel(getString(Res.string.action_turn_on))

            runOnIdle {
                verify(exactly = 1) {
                    screenModel.onCategoryCheckedChange(
                        category = DataCategory.CONTACTS,
                        checked = true,
                    )
                }
            }
        }
    }
}

// The switch leaves its semantics to the row, so the test taps where the switch is drawn.
private fun SemanticsNodeInteraction.clickSwitch() {
    performTouchInput {
        click(position = centerRight - Offset(x = SwitchCenterEndOffset.toPx(), y = 0f))
    }
}
