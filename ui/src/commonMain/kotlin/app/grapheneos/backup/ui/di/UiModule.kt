package app.grapheneos.backup.ui.di

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * The bindings that every platform shares. Each platform entry point adds its own module beside
 * this one, with [IoDispatcher].
 */
public val uiModule: Module = module {
    single<CoroutineDispatcher>(qualifier = DefaultDispatcher) { Dispatchers.Default }

    single<CoroutineDispatcher>(qualifier = MainDispatcher) { Dispatchers.Main }
}
