package org.grapheneos.backup.app.android

import android.app.Application
import org.grapheneos.backup.app.android.di.appModule
import org.grapheneos.backup.ui.di.uiModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

internal class BackupApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@BackupApplication)
            modules(modules = listOf(uiModule, appModule))
        }
    }
}
