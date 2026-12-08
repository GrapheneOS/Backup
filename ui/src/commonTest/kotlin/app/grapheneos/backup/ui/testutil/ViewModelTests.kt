package app.grapheneos.backup.ui.testutil

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

/** [block] gets the main dispatcher to pass to the ViewModel, so `runCurrent` drives both. */
internal fun runViewModelTest(
    block: suspend TestScope.(dispatcher: TestDispatcher) -> Unit,
): TestResult {
    return runTest {
        val dispatcher = StandardTestDispatcher(scheduler = testScheduler)

        Dispatchers.setMain(dispatcher = dispatcher)

        try {
            block(dispatcher)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
