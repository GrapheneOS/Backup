package app.grapheneos.backup.ui.choose.data

import kotlinx.coroutines.channels.Channel

internal fun freeSpaceReadings(): Channel<Long> {
    return Channel(capacity = Channel.UNLIMITED)
}
