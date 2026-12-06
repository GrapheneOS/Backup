package org.grapheneos.backup.ui.start.screen

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import org.grapheneos.backup.ui.core.DeviceTheme
import org.grapheneos.backup.ui.core.isExpandedWindow

@Composable
internal fun DeviceStartScreen(
    onOldPhoneClick: () -> Unit,
    onComputerClick: () -> Unit,
    onSkipClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    DeviceStartContent(
        expanded = isExpandedWindow(),
        onOldPhoneClick = onOldPhoneClick,
        onComputerClick = onComputerClick,
        onSkipClick = onSkipClick,
        modifier = modifier,
    )
}

@Preview(name = "Phone", widthDp = 412, heightDp = 880)
@Preview(name = "Tablet portrait", widthDp = 800, heightDp = 1280)
@Preview(name = "Tablet landscape", widthDp = 1280, heightDp = 800)
@Composable
private fun DeviceStartScreenPreview() {
    DeviceTheme {
        DeviceStartScreen(
            onOldPhoneClick = {},
            onComputerClick = {},
            onSkipClick = null,
        )
    }
}
