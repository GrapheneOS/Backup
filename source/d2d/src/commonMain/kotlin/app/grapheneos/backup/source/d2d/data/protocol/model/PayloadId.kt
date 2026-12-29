package app.grapheneos.backup.source.d2d.data.protocol.model

import kotlin.jvm.JvmInline

/** The same for all frames of one stream. The sender chooses it. */
@JvmInline
internal value class PayloadId(
    val value: Long,
)
