package app.grapheneos.backup.ui.choose.category.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import app.grapheneos.backup.ui.choose.category.screen.model.CategoryEffect
import kotlinx.coroutines.flow.Flow

@Composable
internal fun CollectCategoryEffects(
    effects: Flow<CategoryEffect>,
    onPhoneDisconnect: () -> Unit,
    onInventoryFail: () -> Unit,
) {
    val currentOnPhoneDisconnect by rememberUpdatedState(
        newValue = onPhoneDisconnect,
    )
    val currentOnInventoryFail by rememberUpdatedState(
        newValue = onInventoryFail,
    )

    LaunchedEffect(
        key1 = effects,
    ) {
        effects.collect { effect ->
            when (effect) {
                CategoryEffect.PhoneDisconnected -> currentOnPhoneDisconnect()
                CategoryEffect.InventoryFailed -> currentOnInventoryFail()
            }
        }
    }
}
