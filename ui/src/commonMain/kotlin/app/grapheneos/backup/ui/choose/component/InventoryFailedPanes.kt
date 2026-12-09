package app.grapheneos.backup.ui.choose.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.common.components.IllustratedPanes
import app.grapheneos.backup.ui.common.components.ProblemIcon
import app.grapheneos.backup.ui.common.components.ProblemIconSize
import app.grapheneos.backup.ui.common.icons.SmartphoneIcon
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import app.grapheneos.backup.ui.navigation.WindowLayout
import app.grapheneos.backup.ui.navigation.WindowWidthClass
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.p_inventory_body
import app.grapheneos.backup.ui.resources.p_inventory_title
import org.jetbrains.compose.resources.stringResource

private val PreviewLayout = WindowLayout(
    widthClass = WindowWidthClass.Compact,
    short = false,
)

@Composable
internal fun InventoryFailedPanes(
    layout: WindowLayout,
    titleStyle: TextStyle,
    contentPadding: PaddingValues,
    footer: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = stringResource(Res.string.p_inventory_title)

    IllustratedPanes(
        layout = layout,
        contentPadding = contentPadding,
        scrollState = rememberScrollState(),
        heading = {
            Text(
                text = title,
                modifier = Modifier
                    .semantics { heading() },
                style = titleStyle,
            )
        },
        details = {
            Text(
                text = stringResource(Res.string.p_inventory_body),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge,
            )
        },
        // The problem appears without a tap, so TalkBack announces it as a new pane.
        modifier = modifier
            .semantics { paneTitle = title },
        footer = footer,
        leadingHeight = ProblemIconSize,
        leading = {
            ProblemIcon(
                icon = SmartphoneIcon,
            )
        },
    )
}

@PreviewLightDark
@Composable
private fun InventoryFailedPanesPreview() {
    BackupPreviewTheme {
        InventoryFailedPanes(
            layout = PreviewLayout,
            titleStyle = MaterialTheme.typography.headlineLargeEmphasized,
            contentPadding = PaddingValues(top = 72.dp, bottom = 16.dp),
            footer = {},
        )
    }
}
