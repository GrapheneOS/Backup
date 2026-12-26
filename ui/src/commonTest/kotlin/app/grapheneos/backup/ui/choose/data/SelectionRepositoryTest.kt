package app.grapheneos.backup.ui.choose.data

import app.cash.turbine.test
import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.ui.choose.data.model.DataSelection
import app.grapheneos.backup.ui.choose.data.model.MessagesPart
import app.grapheneos.backup.ui.choose.data.model.MessagesSelection
import app.grapheneos.backup.ui.navigation.ConnectionId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.runTest

internal class SelectionRepositoryTest {
    @Test
    fun observeSelection_initially_selectsEverything(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.observeSelection(connectionId = sampleConnectionId).test {
                assertEquals(expected = DataSelection(), actual = awaitItem())
            }
        }
    }

    @Test
    fun observeSelection_categoryChangedWhileObserved_emitsChange(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.observeSelection(connectionId = sampleConnectionId).test {
                skipItems(count = 1)

                repository.setCategoryChecked(
                    connectionId = sampleConnectionId,
                    category = DataCategory.PHOTOS,
                    checked = false,
                )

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
    fun observeSelection_otherConnectionChanged_emitsNothing(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.observeSelection(connectionId = sampleConnectionId).test {
                skipItems(count = 1)

                repository.setCategoryChecked(
                    connectionId = otherConnectionId,
                    category = DataCategory.PHOTOS,
                    checked = false,
                )

                expectNoEvents()
            }
        }
    }

    @Test
    fun clearSelection_changedSelection_selectsEverythingAgain(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.setCategoryChecked(
                connectionId = sampleConnectionId,
                category = DataCategory.PHOTOS,
                checked = false,
            )
            repository.clearSelection(connectionId = sampleConnectionId)

            repository.observeSelection(connectionId = sampleConnectionId).test {
                assertEquals(expected = DataSelection(), actual = awaitItem())
            }
        }
    }

    @Test
    fun clearSelection_otherConnection_keepsItsSelection(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.setCategoryChecked(
                connectionId = otherConnectionId,
                category = DataCategory.PHOTOS,
                checked = false,
            )
            repository.clearSelection(connectionId = sampleConnectionId)

            repository.observeSelection(connectionId = otherConnectionId).test {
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
    fun setCategoryChecked_off_leavesCategoryOut(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.setCategoryChecked(
                connectionId = sampleConnectionId,
                category = DataCategory.PHOTOS,
                checked = false,
            )

            repository.observeSelection(connectionId = sampleConnectionId).test {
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

            repository.setCategoryChecked(
                connectionId = sampleConnectionId,
                category = DataCategory.PHOTOS,
                checked = false,
            )
            repository.setCategoryChecked(
                connectionId = sampleConnectionId,
                category = DataCategory.PHOTOS,
                checked = true,
            )

            repository.observeSelection(connectionId = sampleConnectionId).test {
                assertEquals(expected = DataSelection(), actual = awaitItem())
            }
        }
    }

    @Test
    fun setCategoryChecked_offAndOnAgain_keepsMessagesSelection(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.setMessagesPartChecked(
                connectionId = sampleConnectionId,
                part = MessagesPart.CALLS,
                checked = false,
            )
            repository.setCategoryChecked(
                connectionId = sampleConnectionId,
                category = DataCategory.MESSAGES_CALLS,
                checked = false,
            )
            repository.setCategoryChecked(
                connectionId = sampleConnectionId,
                category = DataCategory.MESSAGES_CALLS,
                checked = true,
            )

            repository.observeSelection(connectionId = sampleConnectionId).test {
                assertEquals(
                    expected = DataSelection(messages = MessagesSelection(calls = false)),
                    actual = awaitItem(),
                )
            }
        }
    }

    @Test
    fun setCategoryChecked_onWithEmptyMessages_selectsEveryPart(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.uncheckEveryMessagesPart()
            repository.setCategoryChecked(
                connectionId = sampleConnectionId,
                category = DataCategory.MESSAGES_CALLS,
                checked = true,
            )

            repository.observeSelection(connectionId = sampleConnectionId).test {
                assertEquals(expected = DataSelection(), actual = awaitItem())
            }
        }
    }

    @Test
    fun setCategoryChecked_otherCategoryOn_keepsMessagesEmpty(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.uncheckEveryMessagesPart()
            repository.setCategoryChecked(
                connectionId = sampleConnectionId,
                category = DataCategory.SETTINGS,
                checked = true,
            )

            repository.observeSelection(connectionId = sampleConnectionId).test {
                assertEquals(
                    expected = MessagesSelection(sms = false, attachments = false, calls = false),
                    actual = awaitItem().messages,
                )
            }
        }
    }

    @Test
    fun setMessagesPartChecked_callsOff_keepsCategoryOn(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.setMessagesPartChecked(
                connectionId = sampleConnectionId,
                part = MessagesPart.CALLS,
                checked = false,
            )

            repository.observeSelection(connectionId = sampleConnectionId).test {
                assertEquals(
                    expected = DataSelection(messages = MessagesSelection(calls = false)),
                    actual = awaitItem(),
                )
            }
        }
    }

    @Test
    fun setMessagesPartChecked_callsOnWhileCategoryOff_selectsOnlyCalls(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.setCategoryChecked(
                connectionId = sampleConnectionId,
                category = DataCategory.MESSAGES_CALLS,
                checked = false,
            )
            repository.setMessagesPartChecked(
                connectionId = sampleConnectionId,
                part = MessagesPart.CALLS,
                checked = true,
            )

            repository.observeSelection(connectionId = sampleConnectionId).test {
                assertEquals(
                    expected = DataSelection(messages = MessagesSelection(sms = false)),
                    actual = awaitItem(),
                )
            }
        }
    }

    @Test
    fun setMessagesPartChecked_smsOnWhileCategoryOff_keepsAttachmentsOff(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.setMessagesPartChecked(
                connectionId = sampleConnectionId,
                part = MessagesPart.ATTACHMENTS,
                checked = false,
            )
            repository.setCategoryChecked(
                connectionId = sampleConnectionId,
                category = DataCategory.MESSAGES_CALLS,
                checked = false,
            )
            repository.setMessagesPartChecked(
                connectionId = sampleConnectionId,
                part = MessagesPart.SMS,
                checked = true,
            )

            repository.observeSelection(connectionId = sampleConnectionId).test {
                assertEquals(
                    expected = DataSelection(
                        messages = MessagesSelection(attachments = false, calls = false),
                    ),
                    actual = awaitItem(),
                )
            }
        }
    }

    @Test
    fun setMessagesPartChecked_everyPartOff_switchesCategoryOff(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.uncheckEveryMessagesPart()

            repository.observeSelection(connectionId = sampleConnectionId).test {
                assertEquals(
                    expected = everyCategoryButMessages,
                    actual = awaitItem().checkedCategories,
                )
            }
        }
    }

    @Test
    fun setMessagesPartChecked_everyPartOff_keepsEmptySelection(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.uncheckEveryMessagesPart()

            repository.observeSelection(connectionId = sampleConnectionId).test {
                assertEquals(
                    expected = MessagesSelection(sms = false, attachments = false, calls = false),
                    actual = awaitItem().messages,
                )
            }
        }
    }

    @Test
    fun setMessagesPartChecked_partOnAfterEveryPartOff_keepsOtherPartsOff(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.uncheckEveryMessagesPart()
            repository.setMessagesPartChecked(
                connectionId = sampleConnectionId,
                part = MessagesPart.SMS,
                checked = true,
            )

            repository.observeSelection(connectionId = sampleConnectionId).test {
                assertEquals(
                    expected = MessagesSelection(attachments = false, calls = false),
                    actual = awaitItem().messages,
                )
            }
        }
    }

    private companion object {
        val otherConnectionId = ConnectionId(value = "other connection")
    }
}
