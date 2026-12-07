package app.grapheneos.backup.ui.start.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.common.components.HexagonIcon
import app.grapheneos.backup.ui.common.components.Pane
import app.grapheneos.backup.ui.common.components.SinglePaneMaxWidth
import app.grapheneos.backup.ui.common.components.TwoPaneMaxWidth
import app.grapheneos.backup.ui.common.icons.InstallMobileIcon
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import app.grapheneos.backup.ui.core.DeviceTheme
import app.grapheneos.backup.ui.core.PreviewDeviceSizes
import app.grapheneos.backup.ui.navigation.WindowLayout
import app.grapheneos.backup.ui.navigation.currentWindowLayout
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.start_body_device
import app.grapheneos.backup.ui.resources.start_title_device
import app.grapheneos.backup.ui.start.component.StartOptions
import org.jetbrains.compose.resources.stringResource

private val BodyMaxWidth = 420.dp
private val CompactHeroIconSize = 72.dp
private val ExpandedHeroIconSize = 96.dp

/** The first screen on a device: where the data to move in comes from, arranged for [layout]. */
@Composable
internal fun DeviceStartScreen(
    layout: WindowLayout,
    onPhoneClick: () -> Unit,
    onComputerClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val options = @Composable {
        StartOptions(
            onPhoneClick = onPhoneClick,
            onComputerClick = onComputerClick,
        )
    }

    Surface(
        modifier = modifier
            .fillMaxSize(),
    ) {
        Box(
            modifier = Modifier
                .safeDrawingPadding(),
            contentAlignment = Alignment.Center,
        ) {
            when (layout) {
                WindowLayout.Compact -> {
                    CompactStart(
                        options = options,
                    )
                }

                WindowLayout.Medium -> {
                    MediumStart(
                        options = options,
                    )
                }

                WindowLayout.Expanded -> {
                    ExpandedStart(
                        options = options,
                    )
                }
            }
        }
    }
}

/** The heading at the top and the options near the bottom, within reach of the thumb. */
@Composable
private fun CompactStart(
    options: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .widthIn(max = SinglePaneMaxWidth)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                start = 24.dp,
                top = 80.dp,
                end = 24.dp,
                bottom = 28.dp,
            ),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        StartHeading(
            iconSize = CompactHeroIconSize,
            titleStyle = MaterialTheme.typography.displaySmallEmphasized,
            modifier = Modifier
                .padding(bottom = 24.dp),
        )
        options()
    }
}

/** The heading and the options together in the middle, so a tall window keeps them close. */
@Composable
private fun MediumStart(
    options: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .widthIn(max = SinglePaneMaxWidth)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(
            space = 48.dp,
            alignment = Alignment.CenterVertically,
        ),
    ) {
        StartHeading(
            iconSize = CompactHeroIconSize,
            titleStyle = MaterialTheme.typography.displaySmallEmphasized,
        )
        options()
    }
}

/** The heading on the left and the options in a pane on the right. */
@Composable
private fun ExpandedStart(
    options: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .widthIn(max = TwoPaneMaxWidth)
            .fillMaxSize()
            .padding(24.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            StartHeading(
                iconSize = ExpandedHeroIconSize,
                titleStyle = MaterialTheme.typography.displayMediumEmphasized,
            )
        }

        Pane(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                options()
            }
        }
    }
}

@Composable
private fun StartHeading(
    iconSize: Dp,
    titleStyle: TextStyle,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        HexagonIcon(
            icon = InstallMobileIcon,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier
                .size(iconSize),
        )
        Text(
            text = stringResource(Res.string.start_title_device),
            modifier = Modifier
                .semantics { heading() },
            style = titleStyle,
        )
        Text(
            text = stringResource(Res.string.start_body_device),
            modifier = Modifier
                .widthIn(max = BodyMaxWidth),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@PreviewLightDark
@Composable
private fun DeviceStartScreenPreview() {
    BackupPreviewTheme {
        DeviceStartScreen(
            layout = WindowLayout.Compact,
            onPhoneClick = {},
            onComputerClick = {},
        )
    }
}

@PreviewDeviceSizes
@Composable
private fun DeviceStartScreenSizesPreview() {
    DeviceTheme {
        DeviceStartScreen(
            layout = currentWindowLayout(),
            onPhoneClick = {},
            onComputerClick = {},
        )
    }
}
