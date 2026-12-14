package app.grapheneos.backup.ui.start.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.common.components.HexagonIcon
import app.grapheneos.backup.ui.common.components.keyboardFocusRing
import app.grapheneos.backup.ui.common.icons.ChevronRightIcon
import app.grapheneos.backup.ui.common.icons.ComputerIcon
import app.grapheneos.backup.ui.common.icons.SmartphoneIcon
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.start_opt_another_phone
import app.grapheneos.backup.ui.resources.start_opt_another_phone_sub
import app.grapheneos.backup.ui.resources.start_opt_computer
import app.grapheneos.backup.ui.resources.start_opt_computer_sub
import kotlin.math.ceil
import org.jetbrains.compose.resources.stringResource

private val OptionIconSize = 56.dp
private val ChevronSize = 24.dp
private val RowOptionPadding = 20.dp
private val RowOptionSpacing = 16.dp

/** The places the data can come from: another phone or a backup on a computer. */
@Composable
internal fun StartOptions(
    onPhoneClick: () -> Unit,
    onComputerClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val phoneTitle = stringResource(Res.string.start_opt_another_phone)
    val phoneSupportingText = stringResource(Res.string.start_opt_another_phone_sub)
    val computerTitle = stringResource(Res.string.start_opt_computer)
    val computerSupportingText = stringResource(Res.string.start_opt_computer_sub)
    val textMeasurer = rememberTextMeasurer()
    val widestWord = remember(
        keys = arrayOf(
            phoneTitle,
            phoneSupportingText,
            computerTitle,
            computerSupportingText,
            typography,
            textMeasurer,
        ),
    ) {
        maxOf(
            textMeasurer.widestWord(text = phoneTitle, style = typography.titleLargeEmphasized),
            textMeasurer.widestWord(text = phoneSupportingText, style = typography.bodyMedium),
            textMeasurer.widestWord(text = computerTitle, style = typography.titleLargeEmphasized),
            textMeasurer.widestWord(text = computerSupportingText, style = typography.bodyMedium),
        )
    }
    val chromeWidth = with(LocalDensity.current) { rowOptionChromeWidth() }

    BoxWithConstraints(
        modifier = modifier,
    ) {
        // A word that wouldn't fit beside the icon puts the icon above the texts.
        val stacked = constraints.maxWidth - chromeWidth < widestWord

        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StartOption(
                title = phoneTitle,
                supportingText = phoneSupportingText,
                icon = SmartphoneIcon,
                containerColor = colors.primaryContainer,
                contentColor = colors.onPrimaryContainer,
                stacked = stacked,
                onClick = onPhoneClick,
            )
            StartOption(
                title = computerTitle,
                supportingText = computerSupportingText,
                icon = ComputerIcon,
                containerColor = colors.tertiaryContainer,
                contentColor = colors.onTertiaryContainer,
                stacked = stacked,
                onClick = onComputerClick,
            )
        }
    }
}

private fun TextMeasurer.widestWord(text: String, style: TextStyle): Int {
    return ceil(measure(text = text, style = style).multiParagraph.intrinsics.minIntrinsicWidth)
        .toInt()
}

// Everything in a row option but its texts, rounded part by part as the row lays them out.
private fun Density.rowOptionChromeWidth(): Int {
    return RowOptionPadding.roundToPx() * 2 + OptionIconSize.roundToPx() +
        RowOptionSpacing.roundToPx() * 2 + ChevronSize.roundToPx()
}

@Composable
private fun StartOption(
    title: String,
    supportingText: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    stacked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = MaterialTheme.shapes.extraLargeIncreased
    val optionIcon = @Composable {
        HexagonIcon(
            icon = icon,
            containerColor = containerColor,
            contentColor = contentColor,
            modifier = Modifier
                .size(OptionIconSize),
        )
    }
    val texts = @Composable {
        OptionTexts(
            title = title,
            supportingText = supportingText,
        )
    }

    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .keyboardFocusRing(
                shape = shape,
            )
            .semantics { role = Role.Button },
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        when {
            stacked -> {
                StackedOptionContent(
                    icon = optionIcon,
                    texts = texts,
                )
            }

            else -> {
                RowOptionContent(
                    icon = optionIcon,
                    texts = texts,
                )
            }
        }
    }
}

@Composable
private fun RowOptionContent(
    icon: @Composable () -> Unit,
    texts: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .padding(RowOptionPadding),
        horizontalArrangement = Arrangement.spacedBy(RowOptionSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        icon()

        Box(
            modifier = Modifier
                .weight(1f),
        ) {
            texts()
        }

        Icon(
            imageVector = ChevronRightIcon,
            contentDescription = null,
            modifier = Modifier
                .size(ChevronSize),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

// A narrow pane gives the texts the whole width of the option.
@Composable
private fun StackedOptionContent(
    icon: @Composable () -> Unit,
    texts: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        icon()
        texts()
    }
}

@Composable
private fun OptionTexts(
    title: String,
    supportingText: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLargeEmphasized,
        )
        Text(
            text = supportingText,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@PreviewLightDark
@Composable
private fun StartOptionsPreview() {
    BackupPreviewTheme {
        StartOptions(
            onPhoneClick = {},
            onComputerClick = {},
            modifier = Modifier
                .padding(24.dp),
        )
    }
}
