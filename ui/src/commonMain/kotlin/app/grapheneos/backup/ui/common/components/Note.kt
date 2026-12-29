package app.grapheneos.backup.ui.common.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.common.icons.FolderCopyIcon
import app.grapheneos.backup.ui.common.icons.InfoIcon
import app.grapheneos.backup.ui.common.icons.ShieldIcon
import app.grapheneos.backup.ui.common.icons.TouchAppIcon
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.connect_confirm_note
import app.grapheneos.backup.ui.resources.folders_note
import app.grapheneos.backup.ui.resources.msgs_whole_note
import app.grapheneos.backup.ui.resources.settings_security_body
import app.grapheneos.backup.ui.resources.settings_security_title
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private const val CAPITAL_HEIGHT_FRACTION = 0.7f

// Lines the text up with the icons of the CheckboxListItem rows above it.
private val FootnoteIconSpacing = 24.dp

// Points to an action the user takes elsewhere, such as on the other phone.
@Composable
internal fun ActionNote(
    icon: ImageVector,
    title: StringResource,
    modifier: Modifier = Modifier,
) {
    NoteSurface(
        icon = icon,
        color = MaterialTheme.colorScheme.tertiaryContainer,
        firstLineStyle = MaterialTheme.typography.titleMedium,
        modifier = modifier,
    ) {
        Text(
            text = stringResource(title),
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

@Composable
internal fun PlainNote(
    icon: ImageVector,
    text: StringResource,
    modifier: Modifier = Modifier,
    title: StringResource? = null,
) {
    NoteSurface(
        icon = icon,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        firstLineStyle = when (title) {
            null -> MaterialTheme.typography.bodyMedium
            else -> MaterialTheme.typography.titleMedium
        },
        modifier = modifier,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (title != null) {
                Text(
                    text = stringResource(title),
                    style = MaterialTheme.typography.titleMedium,
                )
            }

            Text(
                text = stringResource(text),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

/** Explains the whole list above it, so unlike a note it has no container. */
@Composable
internal fun Footnote(
    icon: ImageVector,
    text: StringResource,
    modifier: Modifier = Modifier,
) {
    CompositionLocalProvider(
        value = LocalContentColor provides MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        IconAtFirstLine(
            icon = icon,
            firstLineStyle = MaterialTheme.typography.bodyMedium,
            spacing = FootnoteIconSpacing,
            modifier = modifier,
        ) {
            Text(
                text = stringResource(text),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun NoteSurface(
    icon: ImageVector,
    color: Color,
    firstLineStyle: TextStyle,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.largeIncreased,
        color = color,
    ) {
        IconAtFirstLine(
            icon = icon,
            firstLineStyle = firstLineStyle,
            spacing = 16.dp,
            modifier = Modifier
                .padding(
                    horizontal = 20.dp,
                    vertical = 16.dp,
                ),
            content = content,
        )
    }
}

@Composable
private fun IconAtFirstLine(
    icon: ImageVector,
    firstLineStyle: TextStyle,
    spacing: Dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val capitalHeight = with(LocalDensity.current) {
        firstLineStyle.fontSize.toPx() * CAPITAL_HEIGHT_FRACTION
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(spacing),
    ) {
        // Centers the icon on the capital letters of the first line. The line height can't be used:
        // at a large font scale Android makes the line taller than lineHeight.toDp() returns.
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier
                .alignBy { measured ->
                    measured.measuredHeight / 2 + (capitalHeight / 2).roundToInt()
                },
        )
        Box(
            modifier = Modifier
                .alignByBaseline(),
        ) {
            content()
        }
    }
}

@PreviewLightDark
@Composable
private fun NotePreview() {
    BackupPreviewTheme {
        Column(
            modifier = Modifier
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ActionNote(
                icon = TouchAppIcon,
                title = Res.string.connect_confirm_note,
            )
            PlainNote(
                icon = InfoIcon,
                text = Res.string.msgs_whole_note,
            )
            PlainNote(
                icon = ShieldIcon,
                text = Res.string.settings_security_body,
                title = Res.string.settings_security_title,
            )
            Footnote(
                icon = FolderCopyIcon,
                text = Res.string.folders_note,
            )
        }
    }
}
