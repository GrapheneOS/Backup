package app.grapheneos.backup.ui.choose.data

import app.cash.turbine.test
import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.source.d2d.data.model.SettingsGroup
import app.grapheneos.backup.ui.choose.data.model.DataSelection
import app.grapheneos.backup.ui.choose.data.model.ItemSelection
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.runTest

internal class SelectionRepositorySettingsTest {
    @Test
    fun setSettingsGroupChecked_off_leavesGroupOut(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.setGroupChecked(group = SettingsGroup.APPEARANCE, checked = false)

            repository.observeSelection(connectionId = sampleConnectionId).test {
                assertEquals(
                    expected = DataSelection(settings = onlyTextSize),
                    actual = awaitItem(),
                )
            }
        }
    }

    @Test
    fun setSettingsGroupChecked_onAgain_selectsEverything(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.setGroupChecked(group = SettingsGroup.APPEARANCE, checked = false)
            repository.setGroupChecked(group = SettingsGroup.APPEARANCE, checked = true)

            repository.observeSelection(connectionId = sampleConnectionId).test {
                assertEquals(expected = DataSelection(), actual = awaitItem())
            }
        }
    }

    @Test
    fun setSettingsGroupChecked_onWhileCategoryOff_selectsOnlyThatGroup(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.setSettingsChecked(checked = false)
            repository.setGroupChecked(group = SettingsGroup.TEXT_SIZE, checked = true)

            repository.observeSelection(connectionId = sampleConnectionId).test {
                assertEquals(
                    expected = DataSelection(settings = onlyTextSize),
                    actual = awaitItem(),
                )
            }
        }
    }

    @Test
    fun setSettingsGroupChecked_everyGroupOff_switchesCategoryOff(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.uncheckEveryGroup()

            repository.observeSelection(connectionId = sampleConnectionId).test {
                assertEquals(expected = nothingInSettings, actual = awaitItem())
            }
        }
    }

    @Test
    fun setSettingsGroupChecked_onlySupportedGroupOff_switchesCategoryOff(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.setSettingsGroupChecked(
                connectionId = sampleConnectionId,
                group = SettingsGroup.APPEARANCE,
                checked = false,
                supportedGroups = setOf(SettingsGroup.APPEARANCE),
            )

            repository.observeSelection(connectionId = sampleConnectionId).test {
                assertEquals(expected = nothingInSettings, actual = awaitItem())
            }
        }
    }

    @Test
    fun setSettingsGroupChecked_offWithNoGroupSupported_switchesCategoryOff(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.setSettingsGroupChecked(
                connectionId = sampleConnectionId,
                group = SettingsGroup.APPEARANCE,
                checked = false,
                supportedGroups = emptySet(),
            )

            repository.observeSelection(connectionId = sampleConnectionId).test {
                assertEquals(expected = nothingInSettings, actual = awaitItem())
            }
        }
    }

    @Test
    fun setSettingsGroupChecked_groupOnAfterEveryGroupOff_keepsOtherGroupOff(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.uncheckEveryGroup()
            repository.setGroupChecked(group = SettingsGroup.TEXT_SIZE, checked = true)

            repository.observeSelection(connectionId = sampleConnectionId).test {
                assertEquals(
                    expected = DataSelection(settings = onlyTextSize),
                    actual = awaitItem(),
                )
            }
        }
    }

    @Test
    fun setCategoryChecked_offAndOnAgain_keepsSettingsSelection(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.setGroupChecked(group = SettingsGroup.APPEARANCE, checked = false)
            repository.setSettingsChecked(checked = false)
            repository.setSettingsChecked(checked = true)

            repository.observeSelection(connectionId = sampleConnectionId).test {
                assertEquals(
                    expected = DataSelection(settings = onlyTextSize),
                    actual = awaitItem(),
                )
            }
        }
    }

    @Test
    fun setCategoryChecked_onWithEmptySettings_selectsEveryGroup(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.uncheckEveryGroup()
            repository.setSettingsChecked(checked = true)

            repository.observeSelection(connectionId = sampleConnectionId).test {
                assertEquals(expected = DataSelection(), actual = awaitItem())
            }
        }
    }

    @Test
    fun setCategoryChecked_otherCategoryOn_keepsSettingsEmpty(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.uncheckEveryGroup()
            repository.setCategoryChecked(
                connectionId = sampleConnectionId,
                category = DataCategory.MESSAGES_CALLS,
                checked = true,
            )

            repository.observeSelection(connectionId = sampleConnectionId).test {
                assertEquals(expected = nothingInSettings, actual = awaitItem())
            }
        }
    }

    private fun SelectionRepository.setSettingsChecked(checked: Boolean) {
        setCategoryChecked(
            connectionId = sampleConnectionId,
            category = DataCategory.SETTINGS,
            checked = checked,
        )
    }

    private fun SelectionRepository.setGroupChecked(group: SettingsGroup, checked: Boolean) {
        setSettingsGroupChecked(
            connectionId = sampleConnectionId,
            group = group,
            checked = checked,
            supportedGroups = SettingsGroup.entries.toSet(),
        )
    }

    private fun SelectionRepository.uncheckEveryGroup() {
        SettingsGroup.entries.forEach { group ->
            setGroupChecked(group = group, checked = false)
        }
    }

    private companion object {
        val nothingInSettings = DataSelection(
            checkedCategories = everyCategoryButSettings,
            settings = ItemSelection.Only(items = emptySet()),
        )
    }
}
