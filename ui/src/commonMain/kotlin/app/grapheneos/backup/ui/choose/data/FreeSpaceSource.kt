package app.grapheneos.backup.ui.choose.data

import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

internal interface FreeSpaceSource {
    /** Emits nothing when the platform can't tell. */
    fun observeFreeSpace(): Flow<Long>
}

internal class FreeSpaceSourceImpl(
    private val ioDispatcher: CoroutineDispatcher,
    private val readFreeSpace: () -> Long?,
) : FreeSpaceSource {
    override fun observeFreeSpace(): Flow<Long> {
        val readings = flow {
            var bytes = readFreeSpace()

            while (bytes != null) {
                emit(bytes)
                delay(READ_INTERVAL)
                bytes = readFreeSpace()
            }
        }

        return readings
            .distinctUntilChanged()
            .flowOn(ioDispatcher)
    }

    private companion object {
        private val READ_INTERVAL = 2.seconds
    }
}
