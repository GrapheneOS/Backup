package app.grapheneos.backup.ui.choose.data

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

internal interface FreeSpaceSource {
    /** Reads the free space once per collection. Emits nothing when the platform can't tell. */
    fun observeFreeSpace(): Flow<Long>
}

internal class FreeSpaceSourceImpl(
    private val ioDispatcher: CoroutineDispatcher,
    private val readFreeSpace: () -> Long?,
) : FreeSpaceSource {
    override fun observeFreeSpace(): Flow<Long> {
        val reading = flow {
            val bytes = readFreeSpace()

            if (bytes != null) {
                emit(bytes)
            }
        }

        return reading.flowOn(ioDispatcher)
    }
}
