package app.grapheneos.backup.source.d2d.data.protocol.model

import kotlin.jvm.JvmInline

/** A random text, a new one for every session. */
@JvmInline
internal value class SessionId(
    val value: String,
)
