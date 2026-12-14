package app.grapheneos.backup

import android.app.Application
import app.grapheneos.backup.di.appModule
import app.grapheneos.backup.ui.di.deviceUiModule
import app.grapheneos.backup.ui.di.uiModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

internal class BackupApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@BackupApplication)
            modules(modules = listOf(uiModule, deviceUiModule, appModule))
        }
    }
}
