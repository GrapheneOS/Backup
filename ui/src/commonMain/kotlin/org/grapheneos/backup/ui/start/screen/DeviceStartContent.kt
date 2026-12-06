package org.grapheneos.backup.ui.start.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.grapheneos.backup.ui.common.components.HexagonIcon
import org.grapheneos.backup.ui.common.components.Pane
import org.grapheneos.backup.ui.common.components.SinglePaneMaxWidth
import org.grapheneos.backup.ui.common.components.TwoPaneMaxWidth
import org.grapheneos.backup.ui.common.components.keyboardFocusRing
import org.grapheneos.backup.ui.common.icons.InstallMobileIcon
import org.grapheneos.backup.ui.resources.Res
import org.grapheneos.backup.ui.resources.action_skip
import org.grapheneos.backup.ui.resources.start_body_device
import org.grapheneos.backup.ui.resources.start_title_device
import org.grapheneos.backup.ui.start.component.StartOptions
import org.jetbrains.compose.resources.stringResource

private val BodyMaxWidth = 420.dp
private val CompactHeroIconSize = 72.dp
private val ExpandedHeroIconSize = 96.dp

@Composable
internal fun DeviceStartContent(
    expanded: Boolean,
    onOldPhoneClick: () -> Unit,
    onComputerClick: () -> Unit,
    onSkipClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val options = @Composable {
        StartOptions(
            onOldPhoneClick = onOldPhoneClick,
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
            when {
                expanded -> {
                    ExpandedStart(
                        onSkipClick = onSkipClick,
                        options = options,
                    )
                }

                else -> {
                    CompactStart(
                        onSkipClick = onSkipClick,
                        options = options,
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactStart(
    onSkipClick: (() -> Unit)?,
    options: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Without Skip there is no bottom bar, so the options keep its bottom padding.
    val optionsBottomPadding = when (onSkipClick) {
        null -> 28.dp
        else -> 12.dp
    }

    Column(
        modifier = modifier
            .widthIn(max = SinglePaneMaxWidth)
            .fillMaxSize()
            .padding(horizontal = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = optionsBottomPadding),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            StartHeading(
                expanded = false,
                modifier = Modifier
                    .padding(
                        top = 80.dp,
                        bottom = 24.dp,
                    ),
            )
            options()
        }

        if (onSkipClick != null) {
            SkipAction(
                onSkipClick = onSkipClick,
            )
        }
    }
}

@Composable
private fun ExpandedStart(
    onSkipClick: (() -> Unit)?,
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
                .padding(horizontal = 24.dp),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Center,
            ) {
                StartHeading(
                    expanded = true,
                )
            }

            if (onSkipClick != null) {
                SkipAction(
                    onSkipClick = onSkipClick,
                    modifier = Modifier
                        .padding(top = 12.dp),
                )
            }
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
    expanded: Boolean,
    modifier: Modifier = Modifier,
) {
    val iconSize = when {
        expanded -> ExpandedHeroIconSize
        else -> CompactHeroIconSize
    }
    val titleStyle = when {
        expanded -> MaterialTheme.typography.displayMediumEmphasized
        else -> MaterialTheme.typography.displaySmallEmphasized
    }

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

@Composable
private fun SkipAction(
    onSkipClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .padding(bottom = 28.dp),
    ) {
        TextButton(
            onClick = onSkipClick,
            modifier = Modifier
                // Screen readers reach Skip after the options, as they reach a bottom bar last.
                .semantics { traversalIndex = 1f }
                .keyboardFocusRing(
                    cornerRadius = Dp.Infinity,
                ),
        ) {
            Text(
                text = stringResource(Res.string.action_skip),
            )
        }
    }
}
