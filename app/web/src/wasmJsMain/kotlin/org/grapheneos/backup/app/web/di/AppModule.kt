package org.grapheneos.backup.app.web.di

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import org.grapheneos.backup.ui.di.IoDispatcher
import org.koin.core.module.Module
import org.koin.dsl.module

internal val appModule: Module = module {
    // Wasm has no Dispatchers.IO: blocking work shares the default dispatcher.
    single<CoroutineDispatcher>(qualifier = IoDispatcher) { Dispatchers.Default }
}
