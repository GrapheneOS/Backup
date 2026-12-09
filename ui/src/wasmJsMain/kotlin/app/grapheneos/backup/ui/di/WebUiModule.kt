package app.grapheneos.backup.ui.di

import app.grapheneos.backup.ui.choose.data.FreeSpaceSource
import app.grapheneos.backup.ui.choose.data.FreeSpaceSourceImpl
import org.koin.core.module.Module
import org.koin.dsl.module

public val webUiModule: Module = module {
    single<FreeSpaceSource> {
        FreeSpaceSourceImpl(
            ioDispatcher = get(qualifier = IoDispatcher),
            // Free space is known only once the user picks a folder to save to.
            readFreeSpace = { null },
        )
    }
}
