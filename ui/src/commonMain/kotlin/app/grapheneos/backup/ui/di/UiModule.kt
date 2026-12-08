package app.grapheneos.backup.ui.di

import app.grapheneos.backup.ui.connect.data.PhoneConnectionSource
import app.grapheneos.backup.ui.connect.data.PhoneConnectionSourceImpl
import app.grapheneos.backup.ui.connect.screen.ConnectViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * The bindings that every platform shares. Each platform entry point adds its own module beside
 * this one, with [IoDispatcher].
 */
public val uiModule: Module = module {
    single<CoroutineDispatcher>(qualifier = DefaultDispatcher) { Dispatchers.Default }

    single<CoroutineDispatcher>(qualifier = MainDispatcher) { Dispatchers.Main }

    single<PhoneConnectionSource> { PhoneConnectionSourceImpl() }

    viewModel {
        ConnectViewModel(
            phoneConnectionSource = get(),
            mainDispatcher = get(qualifier = MainDispatcher),
        )
    }
}
