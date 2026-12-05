package org.grapheneos.backup.app.android.di

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import org.grapheneos.backup.ui.di.IoDispatcher
import org.koin.core.module.Module
import org.koin.dsl.module

internal val appModule: Module = module {
    single<CoroutineDispatcher>(qualifier = IoDispatcher) { Dispatchers.IO }
}
