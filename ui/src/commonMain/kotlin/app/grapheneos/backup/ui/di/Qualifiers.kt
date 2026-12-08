package app.grapheneos.backup.ui.di

import org.koin.core.qualifier.Qualifier
import org.koin.core.qualifier.named

internal val DefaultDispatcher: Qualifier = named(name = "DefaultDispatcher")

/** Bound by each platform entry point, because Wasm has no `Dispatchers.IO`. */
public val IoDispatcher: Qualifier = named(name = "IoDispatcher")

internal val MainDispatcher: Qualifier = named(name = "MainDispatcher")
