package org.grapheneos.backup.app.web

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import org.grapheneos.backup.app.web.di.appModule
import org.grapheneos.backup.ui.BackupApp
import org.grapheneos.backup.ui.di.uiModule
import org.koin.core.context.startKoin

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    startKoin {
        modules(modules = listOf(uiModule, appModule))
    }

    ComposeViewport {
        BackupApp()
    }
}
