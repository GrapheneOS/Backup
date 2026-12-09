package app.grapheneos.backup.ui.choose.data

import app.cash.turbine.test
import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.ui.choose.data.model.DataSelection
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.runTest

internal class SelectionRepositoryTest {
    @Test
    fun observeSelection_initially_selectsEverything(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.observeSelection().test {
                assertEquals(expected = DataSelection(), actual = awaitItem())
            }
        }
    }

    @Test
    fun setCategoryChecked_off_leavesCategoryOut(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.setCategoryChecked(category = DataCategory.PHOTOS, checked = false)

            repository.observeSelection().test {
                assertEquals(
                    expected = DataSelection(
                        checkedCategories = DataCategory.entries.toSet() - DataCategory.PHOTOS,
                    ),
                    actual = awaitItem(),
                )
            }
        }
    }

    @Test
    fun setCategoryChecked_onAgain_selectsEverything(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.setCategoryChecked(category = DataCategory.PHOTOS, checked = false)
            repository.setCategoryChecked(category = DataCategory.PHOTOS, checked = true)

            repository.observeSelection().test {
                assertEquals(expected = DataSelection(), actual = awaitItem())
            }
        }
    }
}
