package app.grapheneos.backup.ui.di

import android.app.usage.StorageStatsManager
import android.content.Context
import android.hardware.usb.UsbManager
import android.os.storage.StorageManager
import app.grapheneos.backup.source.d2d.data.InventorySource
import app.grapheneos.backup.source.d2d.data.InventorySourceImpl
import app.grapheneos.backup.source.d2d.data.PhoneConnectionSource
import app.grapheneos.backup.source.d2d.data.PhoneConnectionSourceImpl
import app.grapheneos.backup.source.d2d.data.UsbDeviceSource
import app.grapheneos.backup.source.d2d.data.UsbDeviceSourceImpl
import app.grapheneos.backup.ui.choose.data.FreeSpaceSource
import app.grapheneos.backup.ui.choose.data.FreeSpaceSourceImpl
import app.grapheneos.backup.ui.choose.data.SelectionRepository
import app.grapheneos.backup.ui.choose.data.SelectionRepositoryImpl
import app.grapheneos.backup.ui.choose.messages.screen.MessagesCallsViewModel
import app.grapheneos.backup.ui.choose.screen.ChooseReducer
import app.grapheneos.backup.ui.choose.screen.ChooseReducerImpl
import app.grapheneos.backup.ui.choose.screen.ChooseViewModel
import app.grapheneos.backup.ui.choose.settings.screen.SettingsViewModel
import app.grapheneos.backup.ui.connect.screen.ConnectReducer
import app.grapheneos.backup.ui.connect.screen.ConnectReducerImpl
import app.grapheneos.backup.ui.connect.screen.ConnectViewModel
import java.io.IOException
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

public val deviceUiModule: Module = module {
    single<UsbDeviceSource> {
        val context = get<Context>()

        UsbDeviceSourceImpl(
            context = context,
            usbManager = context.getSystemService(UsbManager::class.java),
            ioDispatcher = get(qualifier = IoDispatcher),
        )
    }

    single<PhoneConnectionSource> { PhoneConnectionSourceImpl(usbDeviceSource = get()) }

    factory<ConnectReducer> { ConnectReducerImpl() }

    viewModel {
        ConnectViewModel(
            phoneConnectionSource = get(),
            reducer = get(),
            mainDispatcher = get(qualifier = MainDispatcher),
        )
    }

    single<FreeSpaceSource> {
        val storageStatsManager = get<Context>().getSystemService(StorageStatsManager::class.java)

        FreeSpaceSourceImpl(
            ioDispatcher = get(qualifier = IoDispatcher),
            readFreeSpace = { readFreeBytes(storageStatsManager = storageStatsManager) },
        )
    }

    single<InventorySource> { InventorySourceImpl() }

    single<SelectionRepository> { SelectionRepositoryImpl() }

    factory<ChooseReducer> { ChooseReducerImpl() }

    viewModel { parameters ->
        ChooseViewModel(
            connectionId = parameters.get(),
            inventorySource = get(),
            freeSpaceSource = get(),
            selectionRepository = get(),
            reducer = get(),
            mainDispatcher = get(qualifier = MainDispatcher),
        )
    }

    viewModel { parameters ->
        MessagesCallsViewModel(
            connectionId = parameters.get(),
            inventorySource = get(),
            selectionRepository = get(),
            mainDispatcher = get(qualifier = MainDispatcher),
        )
    }

    viewModel { parameters ->
        SettingsViewModel(
            connectionId = parameters.get(),
            inventorySource = get(),
            selectionRepository = get(),
            mainDispatcher = get(qualifier = MainDispatcher),
        )
    }
}

// Counts the cache that the system can clear too, unlike StatFs.
private fun readFreeBytes(storageStatsManager: StorageStatsManager): Long? {
    return try {
        storageStatsManager.getFreeBytes(StorageManager.UUID_DEFAULT)
    } catch (_: IOException) {
        null
    }
}
