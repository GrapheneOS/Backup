package app.grapheneos.backup.ui.start.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.common.components.FittedColumn
import app.grapheneos.backup.ui.common.components.HexagonIcon
import app.grapheneos.backup.ui.common.components.Pane
import app.grapheneos.backup.ui.common.components.ScreenFrame
import app.grapheneos.backup.ui.common.components.ShortTwoPanesPadding
import app.grapheneos.backup.ui.common.components.SinglePaneMaxWidth
import app.grapheneos.backup.ui.common.components.TwoPanes
import app.grapheneos.backup.ui.common.icons.InstallMobileIcon
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import app.grapheneos.backup.ui.core.DeviceTheme
import app.grapheneos.backup.ui.core.PreviewDeviceSizes
import app.grapheneos.backup.ui.navigation.WindowLayout
import app.grapheneos.backup.ui.navigation.WindowWidthClass
import app.grapheneos.backup.ui.navigation.currentWindowLayout
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.start_body_device
import app.grapheneos.backup.ui.resources.start_title_device
import app.grapheneos.backup.ui.start.component.StartOptions
import org.jetbrains.compose.resources.stringResource

private val BodyMaxWidth = 420.dp

private val NarrowTwoPanesMaxWidth = 720.dp

private val HeadingSpacing = 16.dp

private val RegularHeroIconSize = 72.dp
private val LargeHeroIconSize = 96.dp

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

    ScreenFrame(
        modifier = modifier,
    ) {
        when (layout.widthClass) {
            WindowWidthClass.Compact -> {
                CompactStart(
                    options = options,
                )
            }

            WindowWidthClass.Medium -> {
                MediumStart(
                    options = options,
                )
            }

            WindowWidthClass.Expanded -> {
                ExpandedStart(
                    options = options,
                )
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
            large = false,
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
            large = false,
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
    BoxWithConstraints(
        modifier = modifier,
    ) {
        // Half of a narrow window is narrower than a phone, so each pane gives up part of its room.
        val narrow = maxWidth < NarrowTwoPanesMaxWidth
        val optionsMargin = when {
            narrow -> 16.dp
            else -> 32.dp
        }

        TwoPanes(
            start = {
                // Large text in a short window drops the icon, then the pane margins.
                FittedColumn(
                    contentPadding = PaddingValues(horizontal = 24.dp),
                    required = {
                        StartTexts(
                            large = !narrow,
                        )
                    },
                    modifier = Modifier
                        .verticalScroll(state = rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically,
                    leadingHeight = heroIconSize(large = !narrow),
                    leading = {
                        StartIcon(
                            large = !narrow,
                        )
                    },
                )
            },
            end = {
                Pane {
                    Column(
                        modifier = Modifier
                            .verticalScroll(state = rememberScrollState())
                            .padding(
                                horizontal = optionsMargin,
                                vertical = 8.dp,
                            ),
                        verticalArrangement = Arrangement.Center,
                    ) {
                        options()
                    }
                }
            },
            shortContentPadding = ShortTwoPanesPadding,
        )
    }
}

private fun heroIconSize(large: Boolean): Dp {
    return when {
        large -> LargeHeroIconSize
        else -> RegularHeroIconSize
    }
}

@Composable
private fun StartHeading(
    large: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(HeadingSpacing),
    ) {
        StartIcon(
            large = large,
        )
        StartTexts(
            large = large,
        )
    }
}

@Composable
private fun StartIcon(
    large: Boolean,
    modifier: Modifier = Modifier,
) {
    HexagonIcon(
        icon = InstallMobileIcon,
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = modifier
            .size(heroIconSize(large = large)),
    )
}

@Composable
private fun StartTexts(
    large: Boolean,
    modifier: Modifier = Modifier,
) {
    val titleStyle = when {
        large -> MaterialTheme.typography.displayMediumEmphasized
        else -> MaterialTheme.typography.displaySmallEmphasized
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(HeadingSpacing),
    ) {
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
            layout = WindowLayout(
                widthClass = WindowWidthClass.Compact,
                short = false,
            ),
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
