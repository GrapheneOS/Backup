package app.grapheneos.backup.ui.di

import androidx.lifecycle.viewModelScope
import app.grapheneos.backup.ui.connect.screen.ConnectViewModel
import app.grapheneos.backup.ui.testutil.runViewModelTest
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.TestResult
import org.koin.core.module.Module
import org.koin.dsl.koinApplication
import org.koin.dsl.module

internal class UiModuleTest {
    @Test
    fun uiModule_platformBindings_resolvesConnectViewModel(): TestResult {
        return runViewModelTest { dispatcher ->
            val application = koinApplication {
                modules(modules = listOf(uiModule, platformModule(dispatcher = dispatcher)))
            }

            val viewModel = application.koin.getOrNull<ConnectViewModel>()
            viewModel?.viewModelScope?.cancel()
            application.close()

            assertNotNull(actual = viewModel)
        }
    }

    private fun platformModule(dispatcher: CoroutineDispatcher): Module {
        return module {
            single<CoroutineDispatcher>(qualifier = IoDispatcher) { dispatcher }
        }
    }
}
