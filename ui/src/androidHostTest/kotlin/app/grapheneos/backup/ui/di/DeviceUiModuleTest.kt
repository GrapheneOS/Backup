package app.grapheneos.backup.ui.di

import android.app.usage.StorageStatsManager
import android.content.Context
import android.os.storage.StorageManager
import androidx.lifecycle.viewModelScope
import app.grapheneos.backup.ui.choose.data.FreeSpaceSource
import app.grapheneos.backup.ui.choose.data.SelectionRepository
import app.grapheneos.backup.ui.choose.data.model.FolderCategory
import app.grapheneos.backup.ui.choose.data.sampleConnectionId
import app.grapheneos.backup.ui.choose.folders.screen.FoldersViewModel
import app.grapheneos.backup.ui.choose.messages.screen.MessagesCallsViewModel
import app.grapheneos.backup.ui.choose.screen.ChooseViewModel
import app.grapheneos.backup.ui.choose.settings.screen.SettingsViewModel
import app.grapheneos.backup.ui.connect.screen.ConnectViewModel
import app.grapheneos.backup.ui.testutil.runViewModelTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertSame
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.runner.RunWith
import org.koin.core.parameter.parametersOf
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
internal class DeviceUiModuleTest {
    private val storageStatsManager: StorageStatsManager
        get() {
            return RuntimeEnvironment.getApplication()
                .getSystemService(StorageStatsManager::class.java)
        }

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

    @Test
    fun deviceUiModule_freeSpaceSource_readsInternalStorage() {
        shadowOf(storageStatsManager).setStorageDeviceFreeAndTotalBytes(
            StorageManager.UUID_DEFAULT,
            FREE_BYTES,
            TOTAL_BYTES,
        )

        assertEquals(expected = listOf(FREE_BYTES), actual = readFreeSpace())
    }

    @Test
    fun deviceUiModule_freeSpaceUnreadable_emitsNothing() {
        shadowOf(storageStatsManager).removeStorageDevice(StorageManager.UUID_DEFAULT)

        assertEquals(expected = emptyList(), actual = readFreeSpace())
    }

    @Test
    fun deviceUiModule_addedToUiModule_resolvesChooseViewModel() {
        runViewModelTest { dispatcher ->
            val application = koinApplication {
                modules(
                    modules = listOf(
                        uiModule,
                        deviceUiModule,
                        module {
                            single<Context> { RuntimeEnvironment.getApplication() }

                            single<CoroutineDispatcher>(qualifier = IoDispatcher) { dispatcher }
                        },
                    ),
                )
            }

            val viewModel = application.koin.getOrNull<ChooseViewModel>(
                parameters = { parametersOf(sampleConnectionId) },
            )
            viewModel?.viewModelScope?.cancel()
            application.close()

            assertNotNull(actual = viewModel)
        }
    }

    @Test
    fun deviceUiModule_addedToUiModule_resolvesMessagesCallsViewModel() {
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

            val viewModel = application.koin.getOrNull<MessagesCallsViewModel>(
                parameters = { parametersOf(sampleConnectionId) },
            )
            viewModel?.viewModelScope?.cancel()
            application.close()

            assertNotNull(actual = viewModel)
        }
    }

    @Test
    fun deviceUiModule_addedToUiModule_resolvesFoldersViewModel() {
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

            val viewModel = application.koin.getOrNull<FoldersViewModel>(
                parameters = { parametersOf(sampleConnectionId, FolderCategory.PHOTOS) },
            )
            viewModel?.viewModelScope?.cancel()
            application.close()

            assertNotNull(actual = viewModel)
        }
    }

    @Test
    fun deviceUiModule_addedToUiModule_resolvesSettingsViewModel() {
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

            val viewModel = application.koin.getOrNull<SettingsViewModel>(
                parameters = { parametersOf(sampleConnectionId) },
            )
            viewModel?.viewModelScope?.cancel()
            application.close()

            assertNotNull(actual = viewModel)
        }
    }

    @Test
    fun deviceUiModule_selectionRepository_resolvesOneInstance() {
        val application = koinApplication {
            modules(modules = listOf(deviceUiModule))
        }

        val first = application.koin.get<SelectionRepository>()
        val second = application.koin.get<SelectionRepository>()
        application.close()

        assertSame(expected = first, actual = second)
    }

    private fun readFreeSpace(): List<Long> {
        val readings = mutableListOf<Long>()

        runTest {
            val ioDispatcher = StandardTestDispatcher(scheduler = testScheduler)
            val application = koinApplication {
                modules(
                    modules = listOf(
                        deviceUiModule,
                        module {
                            single<Context> { RuntimeEnvironment.getApplication() }

                            single<CoroutineDispatcher>(qualifier = IoDispatcher) { ioDispatcher }
                        },
                    ),
                )
            }

            application.koin.get<FreeSpaceSource>().observeFreeSpace().toList(readings)
            application.close()
        }

        return readings
    }

    private companion object {
        private const val FREE_BYTES = 10_000L
        private const val TOTAL_BYTES = 500_000L
    }
}
