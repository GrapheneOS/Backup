package app.grapheneos.backup.ui.choose.screen.model

internal sealed interface ChooseEffect {
    data object StartTransfer : ChooseEffect

    data object PhoneDisconnected : ChooseEffect
}
