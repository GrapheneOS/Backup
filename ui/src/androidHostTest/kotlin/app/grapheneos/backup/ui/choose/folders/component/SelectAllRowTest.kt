package app.grapheneos.backup.ui.choose.folders.component

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import app.grapheneos.backup.ui.core.DeviceTheme
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.cd_state_partial
import app.grapheneos.backup.ui.resources.label_size_gigabytes
import app.grapheneos.backup.ui.resources.select_all
import app.grapheneos.backup.ui.testutil.hasToggleableState
import kotlin.test.Test
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-port")
internal class SelectAllRowTest {
    @Test
    fun selectAllRow_everyFolderSelected_isOn() {
        runComposeUiTest {
            setSelectAllRow(selectedCount = 7)

            onNodeWithText(getString(Res.string.select_all, "7"))
                .assert(hasToggleableState(state = ToggleableState.On))
        }
    }

    @Test
    fun selectAllRow_someFoldersSelected_isPartlyOn() {
        runComposeUiTest {
            setSelectAllRow(selectedCount = 5)

            onNodeWithText(getString(Res.string.select_all, "7"))
                .assert(hasToggleableState(state = ToggleableState.Indeterminate))
        }
    }

    @Test
    fun selectAllRow_nothingSelected_isOff() {
        runComposeUiTest {
            setSelectAllRow(selectedCount = 0)

            onNodeWithText(getString(Res.string.select_all, "7"))
                .assert(hasToggleableState(state = ToggleableState.Off))
        }
    }

    @Test
    fun selectAllRow_someFoldersSelected_tellsScreenReaderHowMany() {
        runComposeUiTest {
            setSelectAllRow(selectedCount = 5)

            onNodeWithText(getString(Res.string.select_all, "7"))
                .assert(
                    SemanticsMatcher.expectValue(
                        key = SemanticsProperties.StateDescription,
                        expectedValue = getString(Res.string.cd_state_partial, "5", "7"),
                    ),
                )
        }
    }

    @Test
    fun selectAllRow_everyFolderSelected_leavesStateToCheckbox() {
        runComposeUiTest {
            setSelectAllRow(selectedCount = 7)

            onNodeWithText(getString(Res.string.select_all, "7"))
                .assert(SemanticsMatcher.keyNotDefined(key = SemanticsProperties.StateDescription))
        }
    }

    @Test
    fun selectAllRow_someFoldersSelected_saysSizeOfAll() {
        runComposeUiTest {
            setSelectAllRow(selectedCount = 5)

            onNodeWithText(getString(Res.string.select_all, "7"))
                .assert(hasText(getString(Res.string.label_size_gigabytes, "23.4")))
        }
    }
}

private fun ComposeUiTest.setSelectAllRow(selectedCount: Int) {
    setContent {
        DeviceTheme {
            SelectAllRow(
                selectedCount = selectedCount,
                totalCount = 7,
                totalBytes = 23_400_000_000,
                onClick = {},
            )
        }
    }
}
