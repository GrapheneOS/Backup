package app.grapheneos.backup.ui.common.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import app.grapheneos.backup.ui.core.PreviewPhoneWindow
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.start_title_device
import org.jetbrains.compose.resources.stringResource

/** Takes the place of a `Scaffold`, because the steps have no app bars. */
@Composable
internal fun ScreenFrame(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Surface(
        modifier = modifier
            .fillMaxSize(),
    ) {
        Box(
            modifier = Modifier
                .safeDrawingPadding(),
            contentAlignment = Alignment.Center,
            content = content,
        )
    }
}

@PreviewPhoneWindow
@Composable
private fun ScreenFramePreview() {
    BackupPreviewTheme {
        ScreenFrame {
            Text(
                text = stringResource(Res.string.start_title_device),
                style = MaterialTheme.typography.headlineLargeEmphasized,
            )
        }
    }
}
