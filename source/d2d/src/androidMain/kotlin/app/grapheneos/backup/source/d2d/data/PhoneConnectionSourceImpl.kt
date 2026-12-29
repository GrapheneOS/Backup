package app.grapheneos.backup.source.d2d.data

import app.grapheneos.backup.source.d2d.data.model.PhoneConnectionEvent
import app.grapheneos.backup.source.d2d.data.model.PhoneDisconnectedException
import app.grapheneos.backup.source.d2d.data.model.PhoneId
import app.grapheneos.backup.source.d2d.data.model.UsbDeviceId
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.channels.SendChannel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn

/**
 * Can't ask the phone to confirm the copy yet, so nothing follows once the app has access to a
 * phone in accessory mode, whether the user just allowed it or the phone came back with access.
 */
public class PhoneConnectionSourceImpl(
    private val usbDeviceSource: UsbDeviceSource,
) : PhoneConnectionSource {
    // Belongs to the newest collector: a Connect screen that is closing still collects while the
    // next one is already open, and must not take its requests.
    @Volatile
    private var permissionRequests: SendChannel<PhoneId>? = null

    private val newSearches = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    override fun observeEvents(): Flow<PhoneConnectionEvent> {
        return channelFlow {
            val requests = Channel<PhoneId>(Channel.CONFLATED)
            permissionRequests = requests

            PhoneLink(
                usbDeviceSource = usbDeviceSource,
                devices = usbDeviceSource.observeDevices().stateIn(scope = this),
                permissionResults = permissionResults(requests = requests),
                newSearches = newSearches,
                events = this,
            ).follow()
        }
    }

    override fun requestPermission(phoneId: PhoneId) {
        permissionRequests?.trySend(phoneId)
    }

    override fun searchAgain() {
        newSearches.tryEmit(Unit)
    }

    private fun permissionResults(
        requests: ReceiveChannel<PhoneId>,
    ): Flow<PhoneConnectionEvent.PermissionResult> {
        return channelFlow {
            requests.receiveAsFlow().collectLatest { phoneId ->
                try {
                    val granted = usbDeviceSource.requestAccess(
                        id = UsbDeviceId(value = phoneId.value),
                    )

                    send(PhoneConnectionEvent.PermissionResult(id = phoneId, granted = granted))
                } catch (_: PhoneDisconnectedException) {
                    // The next Discovery says that the phone left.
                }
            }
        }
    }
}
