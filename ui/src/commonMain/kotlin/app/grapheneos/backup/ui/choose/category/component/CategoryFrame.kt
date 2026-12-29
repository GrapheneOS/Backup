package app.grapheneos.backup.ui.choose.category.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.common.components.Footnote
import app.grapheneos.backup.ui.common.components.SinglePaneMaxWidth
import app.grapheneos.backup.ui.common.components.keyboardFocusRing
import app.grapheneos.backup.ui.common.icons.ArrowBackIcon
import app.grapheneos.backup.ui.common.icons.FolderCopyIcon
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import app.grapheneos.backup.ui.core.PreviewPhoneWindow
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.cat_photos
import app.grapheneos.backup.ui.resources.cd_back
import app.grapheneos.backup.ui.resources.detail_selected_folders_other
import app.grapheneos.backup.ui.resources.folders_note
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

// Keeps large text off the edges of the top bar, which grows only as tall as the text itself. Text
// of the usual size leaves more room than this, so the bar keeps its height.
private val LargeTextMargin = 4.dp

@Composable
internal fun CategoryFrame(
    title: StringResource,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    content: @Composable () -> Unit,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            CategoryTopBar(
                title = title,
                subtitle = subtitle,
                onBackClick = onBackClick,
            )
        },
        containerColor = MaterialTheme.colorScheme.surface,
    ) { contentPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = SinglePaneMaxWidth)
                    .fillMaxSize(),
            ) {
                content()
            }
        }
    }
}

@Composable
private fun CategoryTopBar(
    title: StringResource,
    subtitle: String?,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val titleBottomMargin = when (subtitle) {
        null -> LargeTextMargin
        else -> 0.dp
    }

    TopAppBar(
        title = {
            Text(
                text = stringResource(title),
                modifier = Modifier
                    .padding(
                        top = LargeTextMargin,
                        bottom = titleBottomMargin,
                    )
                    .semantics { heading() },
            )
        },
        subtitle = {
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    modifier = Modifier
                        .padding(bottom = LargeTextMargin),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        },
        modifier = modifier,
        navigationIcon = {
            BackButton(
                onClick = onBackClick,
            )
        },
    )
}

@Composable
private fun BackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // The button's touch area is larger than its circle, and the ring follows the circle.
    val touchSize = LocalMinimumInteractiveComponentSize.current
    val circleSize = IconButtonDefaults.smallContainerSize().width

    IconButton(
        onClick = onClick,
        modifier = modifier
            .keyboardFocusRing(
                shape = CircleShape,
                inset = (touchSize - circleSize) / 2,
            ),
    ) {
        Icon(
            imageVector = ArrowBackIcon,
            contentDescription = stringResource(Res.string.cd_back),
        )
    }
}

@PreviewPhoneWindow
@Composable
private fun CategoryFramePreview() {
    BackupPreviewTheme {
        CategoryFrame(
            title = Res.string.cat_photos,
            onBackClick = {},
            subtitle = stringResource(
                Res.string.detail_selected_folders_other,
                "5",
                "7",
                "22.2 GB",
            ),
        ) {
            Footnote(
                icon = FolderCopyIcon,
                text = Res.string.folders_note,
            )
        }
    }
}
