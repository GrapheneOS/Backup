package app.grapheneos.backup.ui.di

import app.grapheneos.backup.source.d2d.data.PhoneConnectionSource
import app.grapheneos.backup.source.d2d.data.PhoneConnectionSourceImpl
import app.grapheneos.backup.ui.connect.screen.ConnectReducer
import app.grapheneos.backup.ui.connect.screen.ConnectReducerImpl
import app.grapheneos.backup.ui.connect.screen.ConnectViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

public val deviceUiModule: Module = module {
    single<PhoneConnectionSource> { PhoneConnectionSourceImpl() }

    factory<ConnectReducer> { ConnectReducerImpl() }

    viewModel {
        ConnectViewModel(
            phoneConnectionSource = get(),
            reducer = get(),
            mainDispatcher = get(qualifier = MainDispatcher),
        )
    }
}
