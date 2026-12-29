package app.grapheneos.backup.ui.choose.settings.screen

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import app.grapheneos.backup.source.d2d.data.model.SettingsGroup
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.settings_appearance
import app.grapheneos.backup.ui.resources.settings_appearance_body
import app.grapheneos.backup.ui.resources.settings_security_title
import app.grapheneos.backup.ui.resources.settings_text_size
import app.grapheneos.backup.ui.resources.settings_text_size_body
import io.mockk.verify
import kotlin.test.Test
import kotlin.test.assertEquals
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-port")
internal class SettingsScreenGroupRowTest {
    @Test
    fun appearanceRow_shown_saysWhatItCopies() {
        runComposeUiTest {
            val screenModel = createSettingsScreenModel(initialUiState = everyGroupChecked)

            setSettingsScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.settings_appearance))
                .assert(hasText(text = getString(Res.string.settings_appearance_body)))
        }
    }

    @Test
    fun textSizeRow_shown_saysWhatItCopies() {
        runComposeUiTest {
            val screenModel = createSettingsScreenModel(initialUiState = everyGroupChecked)

            setSettingsScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.settings_text_size))
                .assert(hasText(text = getString(Res.string.settings_text_size_body)))
        }
    }

    @Test
    fun groupRow_shown_isCheckbox() {
        runComposeUiTest {
            val screenModel = createSettingsScreenModel(initialUiState = everyGroupChecked)

            setSettingsScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.settings_appearance))
                .assert(
                    SemanticsMatcher.expectValue(
                        key = SemanticsProperties.Role,
                        expectedValue = Role.Checkbox,
                    ),
                )
        }
    }

    @Test
    fun groupRow_checked_isOn() {
        runComposeUiTest {
            val screenModel = createSettingsScreenModel(initialUiState = onlyTextSizeChecked)

            setSettingsScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.settings_text_size)).assertIsOn()
        }
    }

    @Test
    fun groupRow_unchecked_isOff() {
        runComposeUiTest {
            val screenModel = createSettingsScreenModel(initialUiState = onlyTextSizeChecked)

            setSettingsScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.settings_appearance)).assertIsOff()
        }
    }

    @Test
    fun textSizeRow_clickWhileOn_turnsTextSizeOff() {
        runComposeUiTest {
            val screenModel = createSettingsScreenModel(initialUiState = onlyTextSizeChecked)

            setSettingsScreen(screenModel = screenModel)
            onNodeWithText(getString(Res.string.settings_text_size)).performClick()

            runOnIdle {
                verify(exactly = 1) {
                    screenModel.onGroupCheckedChange(
                        group = SettingsGroup.TEXT_SIZE,
                        checked = false,
                    )
                }
            }
        }
    }

    @Test
    fun appearanceRow_clickWhileOff_turnsAppearanceOn() {
        runComposeUiTest {
            val screenModel = createSettingsScreenModel(initialUiState = onlyTextSizeChecked)

            setSettingsScreen(screenModel = screenModel)
            onNodeWithText(getString(Res.string.settings_appearance)).performClick()

            runOnIdle {
                verify(exactly = 1) {
                    screenModel.onGroupCheckedChange(
                        group = SettingsGroup.APPEARANCE,
                        checked = true,
                    )
                }
            }
        }
    }

    @Test
    fun groupTitle_shown_alignsWithNoteTitle() {
        runComposeUiTest {
            val screenModel = createSettingsScreenModel(initialUiState = everyGroupChecked)

            setSettingsScreen(screenModel = screenModel)

            assertEquals(
                expected = textStart(text = Res.string.settings_security_title),
                actual = textStart(text = Res.string.settings_appearance),
            )
        }
    }
}

private suspend fun ComposeUiTest.textStart(text: StringResource): Dp {
    return onNodeWithText(text = getString(text), useUnmergedTree = true)
        .getUnclippedBoundsInRoot()
        .left
}
