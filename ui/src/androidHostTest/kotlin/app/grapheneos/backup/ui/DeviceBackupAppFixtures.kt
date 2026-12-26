package app.grapheneos.backup.ui

import androidx.compose.ui.test.ComposeUiTest
import app.grapheneos.backup.source.d2d.data.InventorySource
import app.grapheneos.backup.source.d2d.data.PhoneConnectionSource
import app.grapheneos.backup.source.d2d.data.model.CategoryInventory
import app.grapheneos.backup.source.d2d.data.model.PhoneConnectionEvent
import app.grapheneos.backup.source.d2d.data.model.PhoneId
import app.grapheneos.backup.source.d2d.data.model.SourcePhone
import app.grapheneos.backup.ui.choose.data.FreeSpaceSource
import app.grapheneos.backup.ui.di.deviceUiModule
import app.grapheneos.backup.ui.di.uiModule
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import org.koin.compose.KoinIsolatedContext
import org.koin.core.KoinApplication
import org.koin.dsl.koinApplication
import org.koin.dsl.module

internal val otherPhone = SourcePhone(id = PhoneId(value = "1"), name = "Other phone")

internal fun ComposeUiTest.showApp(
    application: KoinApplication,
    onFinish: () -> Unit = {},
) {
    setContent {
        KoinIsolatedContext(
            context = application,
        ) {
            DeviceBackupApp(
                onFinish = onFinish,
            )
        }
    }
}

internal fun createApplication(
    connectionAttempts: List<Flow<PhoneConnectionEvent>>,
    inventory: Flow<List<CategoryInventory>>,
): KoinApplication {
    val phoneConnectionSource = mockk<PhoneConnectionSource>(relaxUnitFun = true) {
        every { observeEvents() } returnsMany connectionAttempts
    }
    val inventorySource = mockk<InventorySource> {
        every { observeInventory() } returns inventory
    }
    val freeSpaceSource = mockk<FreeSpaceSource> {
        every { observeFreeSpace() } returns emptyFlow()
    }

    return koinApplication {
        modules(
            modules = listOf(
                uiModule,
                deviceUiModule,
                module {
                    single<PhoneConnectionSource> { phoneConnectionSource }

                    single<InventorySource> { inventorySource }

                    single<FreeSpaceSource> { freeSpaceSource }
                },
            ),
        )
    }
}
