package app.grapheneos.backup.di

import app.grapheneos.backup.ui.di.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import org.koin.core.module.Module
import org.koin.dsl.module

internal val appModule: Module = module {
    single<CoroutineDispatcher>(qualifier = IoDispatcher) { Dispatchers.IO }
}
