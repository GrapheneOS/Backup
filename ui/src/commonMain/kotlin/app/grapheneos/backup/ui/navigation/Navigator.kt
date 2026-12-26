package app.grapheneos.backup.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey

@Stable
internal interface Navigator {
    /**
     * Opens [destination] on top of [from]. Does nothing when [from] isn't the screen shown, such
     * as after a quick second tap on the button that opens [destination].
     */
    fun push(
        from: NavKey,
        destination: NavKey,
    )

    /**
     * Shows [destination] instead of [from]. Does nothing when [from] isn't the screen shown, in
     * case the event that calls this arrives just after the user pressed Back.
     */
    fun replaceTop(
        from: NavKey,
        destination: NavKey,
    )

    /**
     * Closes [from] to show the screen below it. Does nothing when [from] isn't the screen shown,
     * such as after a quick second tap on a Back button or when the event that calls this arrives
     * just after the user pressed Back. Also does nothing when no screen is below it.
     */
    fun close(from: NavKey)

    /**
     * Shows [destination] instead of [from] and every screen below it down to [bottom]. Does
     * nothing when [from] isn't the screen shown, in case the event that calls this arrives just
     * after the user pressed Back, or when [bottom] isn't in the back stack.
     */
    fun replaceDownTo(
        from: NavKey,
        bottom: NavKey,
        destination: NavKey,
    )

    /**
     * Replaces the whole back stack with [destinations], from the first to the one shown. An empty
     * list changes nothing.
     */
    fun reset(destinations: List<NavKey>)

    fun back()

    fun finish()
}

internal class NavigatorImpl(
    private val backStack: MutableList<NavKey>,
    private val navigationReducer: NavigationReducer,
    private val onFinish: () -> Unit,
) : Navigator {
    override fun push(
        from: NavKey,
        destination: NavKey,
    ) {
        navigationReducer.push(
            backStack = backStack,
            from = from,
            destination = destination,
        )
    }

    override fun replaceTop(
        from: NavKey,
        destination: NavKey,
    ) {
        navigationReducer.replaceTop(
            backStack = backStack,
            from = from,
            destination = destination,
        )
    }

    override fun close(from: NavKey) {
        navigationReducer.close(
            backStack = backStack,
            from = from,
        )
    }

    override fun replaceDownTo(
        from: NavKey,
        bottom: NavKey,
        destination: NavKey,
    ) {
        navigationReducer.replaceDownTo(
            backStack = backStack,
            from = from,
            bottom = bottom,
            destination = destination,
        )
    }

    override fun reset(destinations: List<NavKey>) {
        navigationReducer.reset(
            backStack = backStack,
            destinations = destinations,
        )
    }

    override fun back() {
        if (navigationReducer.pop(backStack = backStack)) {
            return
        }

        onFinish()
    }

    override fun finish() {
        onFinish()
    }
}

@Composable
internal fun rememberNavigator(
    backStack: NavBackStack<NavKey>,
    navigationReducer: NavigationReducer,
    onFinish: () -> Unit,
): Navigator {
    val currentOnFinish by rememberUpdatedState(
        newValue = onFinish,
    )

    return remember(
        key1 = backStack,
        key2 = navigationReducer,
    ) {
        NavigatorImpl(
            backStack = backStack,
            navigationReducer = navigationReducer,
            onFinish = { currentOnFinish() },
        )
    }
}

internal val LocalNavigator = staticCompositionLocalOf<Navigator> {
    error("No Navigator was provided")
}
