package app.grapheneos.backup.ui.choose.category.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay

// Counting can end just after the screen opens. Without the delay the loader would flash, and a
// screen reader would announce it.
internal val LOADER_DELAY = 500.milliseconds

@Composable
internal fun rememberLoaderVisible(): Boolean {
    var loaderVisible by remember { mutableStateOf(false) }

    LaunchedEffect(
        key1 = Unit,
    ) {
        delay(LOADER_DELAY)
        loaderVisible = true
    }

    return loaderVisible
}
