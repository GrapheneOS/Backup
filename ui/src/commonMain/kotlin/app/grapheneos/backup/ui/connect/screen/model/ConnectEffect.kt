package app.grapheneos.backup.ui.connect.screen.model

internal sealed interface ConnectEffect {
    data object InventoryReady : ConnectEffect
}
