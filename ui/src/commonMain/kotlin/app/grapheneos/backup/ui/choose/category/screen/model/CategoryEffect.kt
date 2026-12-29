package app.grapheneos.backup.ui.choose.category.screen.model

internal sealed interface CategoryEffect {
    data object PhoneDisconnected : CategoryEffect

    data object InventoryFailed : CategoryEffect
}
