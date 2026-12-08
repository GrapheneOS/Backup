package app.grapheneos.backup.app.web.di

import app.grapheneos.backup.ui.di.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import org.koin.core.module.Module
import org.koin.dsl.module

internal val appModule: Module = module {
    // Wasm has no Dispatchers.IO: blocking work shares the default dispatcher.
    single<CoroutineDispatcher>(qualifier = IoDispatcher) { Dispatchers.Default }
}
