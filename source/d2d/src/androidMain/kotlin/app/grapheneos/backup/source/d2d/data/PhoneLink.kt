package app.grapheneos.backup.source.d2d.data

import android.util.Log
import app.grapheneos.backup.source.d2d.data.model.AccessoryModeException
import app.grapheneos.backup.source.d2d.data.model.AttachedUsbDevice
import app.grapheneos.backup.source.d2d.data.model.PhoneConnectionEvent
import app.grapheneos.backup.source.d2d.data.model.SourcePhone
import app.grapheneos.backup.source.d2d.data.model.UsbDeviceId
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.channels.SendChannel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.withTimeoutOrNull

private const val TAG = "PhoneLink"

/**
 * Follows the phones on the cable for one collector of the events. Handles one change at a time, so
 * a phone that leaves the cable to switch its USB mode stays listed until it is back.
 */
internal class PhoneLink(
    private val usbDeviceSource: UsbDeviceSource,
    private val devices: StateFlow<List<AttachedUsbDevice>>,
    private val permissionResults: Flow<PhoneConnectionEvent.PermissionResult>,
    private val newSearches: Flow<Unit>,
    private val events: SendChannel<PhoneConnectionEvent>,
) {
    private var listedPhones = emptyList<SourcePhone>()

    // Nothing can be copied from a device that didn't switch to accessory mode. It gets another try
    // when the user searches again, or plugs it in again, which gives it a new id.
    private val unusableIds = mutableSetOf<UsbDeviceId>()

    suspend fun follow() {
        merge(
            devices.map { LinkChange.Devices },
            permissionResults.map(LinkChange::Answer),
            newSearches.map { LinkChange.NewSearch },
        ).collect { change ->
            when (change) {
                LinkChange.Devices -> sendDiscoveryIfChanged()

                is LinkChange.Answer -> onPermissionResult(result = change.result)

                LinkChange.NewSearch -> {
                    unusableIds.clear()
                    sendDiscovery()
                }
            }
        }
    }

    private suspend fun sendDiscoveryIfChanged() {
        if (usablePhones() != listedPhones) {
            sendDiscovery()
        }
    }

    private suspend fun sendDiscovery() {
        val phones = usablePhones()

        listedPhones = phones
        events.send(PhoneConnectionEvent.Discovery(phones = phones))
    }

    private fun usablePhones(): List<SourcePhone> {
        return devices.value
            .filter { device -> device.canBePhone() && device.id !in unusableIds }
            .map(AttachedUsbDevice::toSourcePhone)
    }

    private suspend fun onPermissionResult(result: PhoneConnectionEvent.PermissionResult) {
        val phone = devices.value.find { device ->
            device.toPhoneId() == result.id && device.id !in unusableIds
        }

        when {
            // The collector learns from a Discovery that this phone is gone.
            phone == null -> Unit

            result.granted && !phone.isInAccessoryMode() -> switchToAccessoryMode(phone = phone)
            else -> events.send(result)
        }
    }

    private suspend fun switchToAccessoryMode(phone: AttachedUsbDevice) {
        val previousId = phone.toPhoneId()
        val idsBefore = devices.value.map(AttachedUsbDevice::id).toSet()

        events.send(PhoneConnectionEvent.SwitchStarted(id = previousId))

        val accessory = try {
            usbDeviceSource.startAccessoryMode(id = phone.id)
            awaitNewAccessory(idsBefore = idsBefore)
        } catch (_: AccessoryModeException) {
            null
        }

        when (accessory) {
            null -> unusableIds += phone.id

            else -> {
                events.send(
                    PhoneConnectionEvent.Reconnected(
                        previousId = previousId,
                        phone = accessory.toSourcePhone(),
                        hasAccess = usbDeviceSource.hasAccess(id = accessory.id),
                    ),
                )
            }
        }

        sendDiscoveryIfChanged()
    }

    private suspend fun awaitNewAccessory(idsBefore: Set<UsbDeviceId>): AttachedUsbDevice? {
        withTimeoutOrNull(timeout = SWITCH_TIMEOUT) {
            devices.first { list -> list.findNewAccessory(idsBefore = idsBefore) != null }
        }

        // Reads the latest list once more, in case the phone came back just as the time ran out.
        val accessory = devices.value.findNewAccessory(idsBefore = idsBefore)

        if (accessory == null) {
            Log.w(TAG, "The phone agreed to switch but didn't come back in accessory mode")
        }

        return accessory
    }

    private companion object {
        // Android on the other phone gives itself as long to enter accessory mode. A Pixel 6 is back
        // after 1.5 seconds.
        private val SWITCH_TIMEOUT = 10.seconds
    }
}

private sealed interface LinkChange {
    data object Devices : LinkChange

    data class Answer(
        val result: PhoneConnectionEvent.PermissionResult,
    ) : LinkChange

    data object NewSearch : LinkChange
}

private fun List<AttachedUsbDevice>.findNewAccessory(
    idsBefore: Set<UsbDeviceId>,
): AttachedUsbDevice? {
    return find { device -> device.isInAccessoryMode() && device.id !in idsBefore }
}
