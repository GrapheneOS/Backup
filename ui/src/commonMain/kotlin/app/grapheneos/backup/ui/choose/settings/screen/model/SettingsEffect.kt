package app.grapheneos.backup.ui.choose.settings.screen.model

internal sealed interface SettingsEffect {
    data object PhoneDisconnected : SettingsEffect

    data object InventoryFailed : SettingsEffect
}
