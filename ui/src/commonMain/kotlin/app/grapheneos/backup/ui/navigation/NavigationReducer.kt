package app.grapheneos.backup.ui.navigation

import androidx.navigation3.runtime.NavKey

internal interface NavigationReducer {
    fun push(
        backStack: MutableList<NavKey>,
        from: NavKey,
        destination: NavKey,
    )

    fun pop(
        backStack: MutableList<NavKey>,
    ): Boolean

    fun replaceTop(
        backStack: MutableList<NavKey>,
        from: NavKey,
        destination: NavKey,
    )

    fun close(
        backStack: MutableList<NavKey>,
        from: NavKey,
    )

    fun replaceDownTo(
        backStack: MutableList<NavKey>,
        from: NavKey,
        bottom: NavKey,
        destination: NavKey,
    )

    fun reset(
        backStack: MutableList<NavKey>,
        destinations: List<NavKey>,
    )
}

internal class NavigationReducerImpl : NavigationReducer {
    override fun push(
        backStack: MutableList<NavKey>,
        from: NavKey,
        destination: NavKey,
    ) {
        if (from == backStack.lastOrNull() && destination != from) {
            backStack.add(destination)
        }
    }

    override fun pop(
        backStack: MutableList<NavKey>,
    ): Boolean {
        if (backStack.size <= 1) {
            return false
        }

        backStack.removeAt(backStack.lastIndex)

        return true
    }

    override fun replaceTop(
        backStack: MutableList<NavKey>,
        from: NavKey,
        destination: NavKey,
    ) {
        if (from == backStack.lastOrNull()) {
            backStack[backStack.lastIndex] = destination
        }
    }

    override fun close(
        backStack: MutableList<NavKey>,
        from: NavKey,
    ) {
        if (from == backStack.lastOrNull()) {
            pop(backStack = backStack)
        }
    }

    override fun replaceDownTo(
        backStack: MutableList<NavKey>,
        from: NavKey,
        bottom: NavKey,
        destination: NavKey,
    ) {
        val bottomIndex = backStack.indexOf(bottom)

        if (from == backStack.lastOrNull() && bottomIndex >= 0) {
            reset(
                backStack = backStack,
                destinations = backStack.take(bottomIndex) + destination,
            )
        }
    }

    override fun reset(
        backStack: MutableList<NavKey>,
        destinations: List<NavKey>,
    ) {
        if (destinations.isEmpty() || backStack.toList() == destinations) {
            return
        }

        backStack.clear()
        backStack.addAll(destinations)
    }
}
