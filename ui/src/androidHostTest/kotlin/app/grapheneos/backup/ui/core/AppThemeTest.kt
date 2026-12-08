package app.grapheneos.backup.ui.core

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertTrue
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
internal class AppThemeTest {
    @Test
    fun appTheme_light_usesLightSurface() {
        val surface = resolveSurface(darkTheme = false)

        assertTrue(actual = surface.luminance() > MID_LUMINANCE)
    }

    @Test
    fun appTheme_dark_usesDarkSurface() {
        val surface = resolveSurface(darkTheme = true)

        assertTrue(actual = surface.luminance() < MID_LUMINANCE)
    }

    private fun resolveSurface(darkTheme: Boolean): Color {
        var surface = Color.Unspecified

        runComposeUiTest {
            setContent {
                AppTheme(
                    darkTheme = darkTheme,
                ) {
                    surface = MaterialTheme.colorScheme.surface
                }
            }

            waitForIdle()
        }

        return surface
    }

    private companion object {
        const val MID_LUMINANCE = 0.5f
    }
}
