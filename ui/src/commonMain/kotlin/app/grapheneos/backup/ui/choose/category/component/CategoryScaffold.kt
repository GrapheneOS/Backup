package app.grapheneos.backup.ui.choose.category.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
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
import app.grapheneos.backup.ui.common.components.PlainNote
import app.grapheneos.backup.ui.common.components.SinglePaneMaxWidth
import app.grapheneos.backup.ui.common.components.keyboardFocusRing
import app.grapheneos.backup.ui.common.icons.ArrowBackIcon
import app.grapheneos.backup.ui.common.icons.InfoIcon
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import app.grapheneos.backup.ui.core.PreviewPhoneWindow
import app.grapheneos.backup.ui.navigation.WindowLayout
import app.grapheneos.backup.ui.navigation.WindowWidthClass
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.cat_messages_calls
import app.grapheneos.backup.ui.resources.cd_back
import app.grapheneos.backup.ui.resources.msgs_whole_note
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private val PreviewPhoneLayout = WindowLayout(
    widthClass = WindowWidthClass.Compact,
    short = false,
)

/** The [content] elements stand one below another and scroll together under the top bar. */
@Composable
internal fun CategoryScaffold(
    title: StringResource,
    layout: WindowLayout,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val arrangement = categoryArrangementOf(layout = layout)

    Scaffold(
        modifier = modifier,
        topBar = {
            CategoryTopBar(
                title = title,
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
            Column(
                modifier = Modifier
                    .widthIn(max = SinglePaneMaxWidth)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        paddingValues = arrangement.contentPadding,
                    ),
                verticalArrangement = Arrangement.spacedBy(arrangement.itemSpacing),
            ) {
                content()
            }
        }
    }
}

@Composable
private fun CategoryTopBar(
    title: StringResource,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // The button's touch area is larger than its circle, and the ring follows the circle.
    val touchSize = LocalMinimumInteractiveComponentSize.current
    val circleSize = IconButtonDefaults.smallContainerSize().width

    TopAppBar(
        title = {
            Text(
                text = stringResource(title),
                modifier = Modifier
                    .semantics { heading() },
            )
        },
        modifier = modifier,
        navigationIcon = {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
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
        },
    )
}

@PreviewPhoneWindow
@Composable
private fun CategoryScaffoldPreview() {
    BackupPreviewTheme {
        CategoryScaffold(
            title = Res.string.cat_messages_calls,
            layout = PreviewPhoneLayout,
            onBackClick = {},
        ) {
            PlainNote(
                icon = InfoIcon,
                text = Res.string.msgs_whole_note,
                modifier = Modifier
                    .fillMaxWidth(),
            )
        }
    }
}
