package app.grapheneos.backup.ui.connect.navigation

import kotlin.jvm.JvmInline
import kotlinx.serialization.Serializable

@JvmInline
@Serializable
internal value class ConnectionId(
    val value: String,
)
