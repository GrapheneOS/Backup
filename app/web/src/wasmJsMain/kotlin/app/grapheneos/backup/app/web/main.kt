package app.grapheneos.backup.app.web

import androidx.compose.ui.window.ComposeViewport
import app.grapheneos.backup.app.web.di.appModule
import app.grapheneos.backup.ui.WebBackupApp
import app.grapheneos.backup.ui.di.uiModule
import org.koin.core.context.startKoin

fun main() {
    startKoin {
        modules(modules = listOf(uiModule, appModule))
    }

    ComposeViewport {
        WebBackupApp()
    }
}
