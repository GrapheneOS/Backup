package org.grapheneos.backup.app.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import org.grapheneos.backup.ui.DeviceBackupApp

internal class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // The setup wizard starts the app for a result, so only then is the caller known.
        val onSkipClick: (() -> Unit)? = when (callingPackage) {
            SETUP_WIZARD_PACKAGE -> ::skipMigration
            else -> null
        }

        setContent {
            DeviceBackupApp(
                onFinish = ::finish,
                onSkipClick = onSkipClick,
            )
        }
    }

    private fun skipMigration() {
        setResult(RESULT_OK)
        finish()
    }

    private companion object {
        const val SETUP_WIZARD_PACKAGE = "app.grapheneos.setupwizard"
    }
}
