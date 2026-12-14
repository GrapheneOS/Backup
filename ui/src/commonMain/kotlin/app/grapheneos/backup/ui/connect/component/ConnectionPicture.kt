package app.grapheneos.backup.ui.connect.component

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.common.components.IllustratedCable
import app.grapheneos.backup.ui.common.components.IllustratedPhone
import app.grapheneos.backup.ui.common.components.IllustratedPhoneSize
import app.grapheneos.backup.ui.common.components.Pane
import app.grapheneos.backup.ui.connect.screen.model.PictureLook
import app.grapheneos.backup.ui.core.BackupPreviewTheme
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.connect_picture_searching
import app.grapheneos.backup.ui.resources.label_other_phone
import app.grapheneos.backup.ui.resources.label_this_device
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.stringResource

private val CableWidth = 84.dp

// Room for the failed badge, unless the longest words of the labels need it.
private val MinCableWidth = 56.dp

private val LabelSpacing = 8.dp

private val SidePadding = 12.dp

private val PhoneAspectRatio = IllustratedPhoneSize.width / IllustratedPhoneSize.height

private val PreviewLook = PictureLook(
    receiverActive = false,
    senderActive = true,
    searching = true,
    failed = false,
    confirm = false,
    description = Res.string.connect_picture_searching,
)

@Composable
internal fun ConnectionPicture(
    look: PictureLook,
    modifier: Modifier = Modifier,
) {
    val description = stringResource(look.description)

    Pane(
        modifier = modifier,
    ) {
        Layout(
            content = {
                IllustratedPhone(
                    active = look.receiverActive,
                )
                PhoneLabel(
                    text = stringResource(Res.string.label_this_device),
                    active = look.receiverActive,
                )
                IllustratedCable(
                    dashed = look.searching,
                    failed = look.failed,
                    modifier = Modifier
                        .padding(horizontal = 12.dp),
                )
                IllustratedPhone(
                    active = look.senderActive,
                    confirm = look.confirm,
                )
                PhoneLabel(
                    text = stringResource(Res.string.label_other_phone),
                    active = look.senderActive,
                )
            },
            modifier = Modifier
                .padding(vertical = 24.dp)
                .clearAndSetSemantics {
                    contentDescription = description
                    role = Role.Image
                },
            measurePolicy = { measurables, constraints ->
                placeConnection(
                    measurables = measurables,
                    constraints = constraints,
                )
            },
        )
    }
}

@Composable
private fun PhoneLabel(
    text: String,
    active: Boolean,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = when {
            active -> FontWeight.Bold
            else -> FontWeight.Normal
        },
        textAlign = TextAlign.Center,
    )
}

// No label breaks inside a word, and both phones shrink alike to leave the taller label room.
private fun MeasureScope.placeConnection(
    measurables: List<Measurable>,
    constraints: Constraints,
): MeasureResult {
    val (receiverMeasurable, receiverLabelMeasurable, cableMeasurable) = measurables
    val (senderMeasurable, senderLabelMeasurable) = measurables.drop(n = 3)
    val wordWidth = receiverLabelMeasurable.minIntrinsicWidth(height = Constraints.Infinity)
        .coerceAtLeast(senderLabelMeasurable.minIntrinsicWidth(height = Constraints.Infinity))
    val drawingMaxWidth = drawingMaxWidth(
        maxWidth = constraints.maxWidth,
        wordWidth = wordWidth,
    )
    val sidePadding = (constraints.maxWidth - drawingMaxWidth) / 2
    val slotMaxWidth = ((drawingMaxWidth - MinCableWidth.roundToPx()) / 2)
        .coerceAtLeast(wordWidth)
        .coerceAtMost(constraints.maxWidth / 2)
    val labelConstraints = Constraints(maxWidth = slotMaxWidth)
    val receiverLabel = receiverLabelMeasurable.measure(constraints = labelConstraints)
    val senderLabel = senderLabelMeasurable.measure(constraints = labelConstraints)
    val labelHeight = receiverLabel.height.coerceAtLeast(senderLabel.height)
    val labelSpacing = LabelSpacing.roundToPx()
    val phoneSize = phoneSize(
        maxWidth = slotMaxWidth,
        maxHeight = constraints.maxHeight - labelHeight - labelSpacing,
    )
    val phoneConstraints = Constraints.fixed(width = phoneSize.width, height = phoneSize.height)
    val receiver = receiverMeasurable.measure(constraints = phoneConstraints)
    val sender = senderMeasurable.measure(constraints = phoneConstraints)
    val slotWidth = phoneSize.width
        .coerceAtLeast(receiverLabel.width)
        .coerceAtLeast(senderLabel.width)
    val cableWidth = CableWidth.roundToPx()
        .coerceAtMost(drawingMaxWidth - 2 * slotWidth)
        .coerceAtLeast(0)
    val contentWidth = 2 * slotWidth + cableWidth
    val width = constraints.constrainWidth(contentWidth + 2 * sidePadding)
    val left = (width - contentWidth) / 2
    val receiverLeft = left + (slotWidth - phoneSize.width) / 2
    val senderLeft = receiverLeft + slotWidth + cableWidth
    // The cable spans the whole gap between the bodies, also where a wide label widens a slot.
    val cable = cableMeasurable.measure(
        constraints = Constraints.fixedWidth(width = senderLeft - receiverLeft - phoneSize.width),
    )
    // The cable lines up with the middle of the phones, which move down when its badge is taller.
    val phoneTop = ((cable.height - phoneSize.height) / 2).coerceAtLeast(0)
    val cableTop = phoneTop + (phoneSize.height - cable.height) / 2
    val labelTop = phoneTop + phoneSize.height + labelSpacing
    val contentHeight = (labelTop + labelHeight).coerceAtLeast(cableTop + cable.height)
    val height = constraints.constrainHeight(contentHeight)
    val top = (height - contentHeight) / 2

    return layout(width = width, height = height) {
        receiver.placeRelative(x = receiverLeft, y = top + phoneTop)
        receiverLabel.placeRelative(
            x = left + (slotWidth - receiverLabel.width) / 2,
            y = top + labelTop,
        )
        cable.placeRelative(x = receiverLeft + phoneSize.width, y = top + cableTop)
        sender.placeRelative(x = senderLeft, y = top + phoneTop)
        senderLabel.placeRelative(
            x = left + slotWidth + cableWidth + (slotWidth - senderLabel.width) / 2,
            y = top + labelTop,
        )
    }
}

// The side padding gives way first, so the longest word of each label fits beside the cable.
private fun Density.drawingMaxWidth(
    maxWidth: Int,
    wordWidth: Int,
): Int {
    return (maxWidth - 2 * SidePadding.roundToPx())
        .coerceAtLeast(2 * wordWidth + MinCableWidth.roundToPx())
        .coerceAtMost(maxWidth)
}

// A phone keeps its proportions and shrinks only when the labels leave it too little room.
private fun Density.phoneSize(
    maxWidth: Int,
    maxHeight: Int,
): IntSize {
    val height = IllustratedPhoneSize.height.roundToPx()
        .coerceAtMost(maxHeight)
        .coerceAtMost((maxWidth / PhoneAspectRatio).toInt())
        .coerceAtLeast(0)

    return IntSize(
        width = (height * PhoneAspectRatio).roundToInt(),
        height = height,
    )
}

@PreviewLightDark
@Composable
private fun ConnectionPicturePreview() {
    BackupPreviewTheme {
        ConnectionPicture(
            look = PreviewLook,
            modifier = Modifier
                .padding(24.dp),
        )
    }
}
