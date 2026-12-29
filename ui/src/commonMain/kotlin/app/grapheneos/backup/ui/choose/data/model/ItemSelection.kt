package app.grapheneos.backup.ui.choose.data.model

internal sealed interface ItemSelection<out T> {
    // Doesn't list the items: every selection starts with everything, before the other phone has
    // counted what it has.
    data object Everything : ItemSelection<Nothing>

    data class Only<out T>(
        val items: Set<T>,
    ) : ItemSelection<T>
}

internal fun <T> ItemSelection<T>.includes(item: T): Boolean {
    return when (this) {
        ItemSelection.Everything -> true
        is ItemSelection.Only -> item in items
    }
}

internal fun ItemSelection<*>.isEmpty(): Boolean {
    return when (this) {
        ItemSelection.Everything -> false
        is ItemSelection.Only -> items.isEmpty()
    }
}

internal fun <T> ItemSelection<T>.orEverything(): ItemSelection<T> {
    return when {
        isEmpty() -> ItemSelection.Everything
        else -> this
    }
}

internal fun <T> ItemSelection<T>.withItems(
    items: Set<T>,
    checked: Boolean,
    allItems: Set<T>,
): ItemSelection<T> {
    val current = allItems.filter { candidate -> includes(item = candidate) }.toSet()
    val changed = when {
        checked -> current + items
        else -> current - items
    }

    // With no items to choose from, unchecking one must not count as everything being checked.
    val everyItemChecked = changed.isNotEmpty() && changed == allItems

    return when {
        everyItemChecked -> ItemSelection.Everything
        else -> ItemSelection.Only(items = changed)
    }
}

internal fun <T> ItemSelection<T>.withoutMissing(availableItems: Set<T>): ItemSelection<T> {
    return when (this) {
        ItemSelection.Everything -> this
        is ItemSelection.Only -> ItemSelection.Only(items = items.intersect(availableItems))
    }
}
