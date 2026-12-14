package app.grapheneos.backup.ui.connect.screen

import app.grapheneos.backup.source.d2d.data.PhoneConnectionSource
import app.grapheneos.backup.source.d2d.data.model.PhoneConnectionEvent
import app.grapheneos.backup.source.d2d.data.model.PhoneId
import app.grapheneos.backup.source.d2d.data.model.SourcePhone
import app.grapheneos.backup.ui.connect.screen.model.ConnectUiState
import app.grapheneos.backup.ui.connect.screen.model.TransferStage
import dev.mokkery.MockMode
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.mock
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.flow.receiveAsFlow

internal val SEARCH_TIMEOUT = 30.seconds

internal val firstPhone = SourcePhone(id = PhoneId(value = "1"), name = "First phone")
internal val secondPhone = SourcePhone(id = PhoneId(value = "2"), name = "Second phone")
internal val thirdPhone = SourcePhone(id = PhoneId(value = "3"), name = "Third phone")

internal val firstPhoneConfirmRequest = ConnectUiState.Permission(
    phone = firstPhone,
    next = TransferStage.Confirm,
)

internal val secondPhoneConfirmRequest = ConnectUiState.Permission(
    phone = secondPhone,
    next = TransferStage.Confirm,
)

internal val secondPhoneReadRequest = ConnectUiState.Permission(
    phone = secondPhone,
    next = TransferStage.Reading,
)

internal val reconnectedAsSecondPhone = PhoneConnectionEvent.Reconnected(
    previousId = firstPhone.id,
    phone = secondPhone,
)

internal val reconnectedAsThirdPhone = PhoneConnectionEvent.Reconnected(
    previousId = secondPhone.id,
    phone = thirdPhone,
)

internal fun phoneConnectionEvents(): Channel<PhoneConnectionEvent> {
    return Channel(capacity = Channel.UNLIMITED)
}

internal fun createPhoneConnectionSource(
    events: ReceiveChannel<PhoneConnectionEvent> = phoneConnectionEvents(),
): PhoneConnectionSource {
    return mock<PhoneConnectionSource>(mode = MockMode.autoUnit) {
        every { observeEvents() } returns events.receiveAsFlow()
    }
}

internal fun createConnectViewModel(
    dispatcher: CoroutineDispatcher,
    events: ReceiveChannel<PhoneConnectionEvent> = phoneConnectionEvents(),
    source: PhoneConnectionSource = createPhoneConnectionSource(events = events),
): ConnectViewModel {
    return ConnectViewModel(
        phoneConnectionSource = source,
        reducer = ConnectReducerImpl(),
        mainDispatcher = dispatcher,
    )
}
