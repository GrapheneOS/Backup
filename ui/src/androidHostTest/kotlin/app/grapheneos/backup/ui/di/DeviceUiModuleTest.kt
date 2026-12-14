package app.grapheneos.backup.ui.di

import androidx.lifecycle.viewModelScope
import app.grapheneos.backup.ui.connect.screen.ConnectViewModel
import app.grapheneos.backup.ui.testutil.runViewModelTest
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.cancel
import org.koin.dsl.koinApplication
import org.koin.dsl.module

internal class DeviceUiModuleTest {
    @Test
    fun deviceUiModule_addedToUiModule_resolvesConnectViewModel() {
        runViewModelTest { dispatcher ->
            val application = koinApplication {
                modules(
                    modules = listOf(
                        uiModule,
                        deviceUiModule,
                        module {
                            single<CoroutineDispatcher>(qualifier = IoDispatcher) { dispatcher }
                        },
                    ),
                )
            }

            val viewModel = application.koin.getOrNull<ConnectViewModel>()
            viewModel?.viewModelScope?.cancel()
            application.close()

            assertNotNull(actual = viewModel)
        }
    }
}
