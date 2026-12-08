package app.grapheneos.backup.ui.core

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// The web schemes from the neutral seed #5B6B7C, variant Neutral, color spec 2025, with the softer
// error container of every scheme. The background and the surface variant, which the generated
// tokens leave out, repeat the surface and its highest container as the 2025 spec does. The web
// page repeats the light and the dark surface as its background in `styles.css`: change them
// together.
private val WebLightColorScheme = lightColorScheme(
    primary = Color(0xFF5A5F66),
    onPrimary = Color(0xFFF4F8FF),
    primaryContainer = Color(0xFFDEE3EB),
    onPrimaryContainer = Color(0xFF4D5259),
    secondary = Color(0xFF5E5F62),
    onSecondary = Color(0xFFF9F8FC),
    secondaryContainer = Color(0xFFE2E2E5),
    onSecondaryContainer = Color(0xFF505255),
    tertiary = Color(0xFF575E78),
    onTertiary = Color(0xFFFAF8FF),
    tertiaryContainer = Color(0xFFD2D9F8),
    onTertiaryContainer = Color(0xFF444C65),
    error = Color(0xFF9F403D),
    onError = Color(0xFFFFF7F6),
    errorContainer = Color(0xFFFFE5E3),
    onErrorContainer = Color(0xFF7F2927),
    surface = Color(0xFFFCF9F9),
    onSurface = Color(0xFF313234),
    onSurfaceVariant = Color(0xFF5E5F61),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF5F3F4),
    surfaceContainer = Color(0xFFEFEDEF),
    surfaceContainerHigh = Color(0xFFE9E8E9),
    surfaceContainerHighest = Color(0xFFE3E2E4),
    surfaceDim = Color(0xFFDADADC),
    outline = Color(0xFF7A7A7D),
    outlineVariant = Color(0xFFB2B2B4),
    inverseSurface = Color(0xFF0E0E0F),
    inverseOnSurface = Color(0xFF9E9C9D),
    inversePrimary = Color(0xFFF2F7FF),
    background = Color(0xFFFCF9F9),
    onBackground = Color(0xFF313234),
    surfaceVariant = Color(0xFFE3E2E4),
)

private val WebDarkColorScheme = darkColorScheme(
    primary = Color(0xFFC2C7CF),
    onPrimary = Color(0xFF3B4147),
    primaryContainer = Color(0xFF42474E),
    onPrimaryContainer = Color(0xFFCCD1D8),
    secondary = Color(0xFF9D9EA1),
    onSecondary = Color(0xFF1E2023),
    secondaryContainer = Color(0xFF3A3B3E),
    onSecondaryContainer = Color(0xFFBFBFC2),
    tertiary = Color(0xFFE3E7FF),
    onTertiary = Color(0xFF4D546E),
    tertiaryContainer = Color(0xFFD2D9F8),
    onTertiaryContainer = Color(0xFF444C65),
    error = Color(0xFFEE7D77),
    onError = Color(0xFF490106),
    errorContainer = Color(0xFF7F2927),
    onErrorContainer = Color(0xFFFFDAD7),
    surface = Color(0xFF0E0E0F),
    onSurface = Color(0xFFE6E5E7),
    onSurfaceVariant = Color(0xFFABABAD),
    surfaceContainerLowest = Color(0xFF000000),
    surfaceContainerLow = Color(0xFF131314),
    surfaceContainer = Color(0xFF191A1B),
    surfaceContainerHigh = Color(0xFF1F2021),
    surfaceContainerHighest = Color(0xFF252628),
    surfaceDim = Color(0xFF0E0E0F),
    outline = Color(0xFF757577),
    outlineVariant = Color(0xFF47484A),
    inverseSurface = Color(0xFFFCF9F9),
    inverseOnSurface = Color(0xFF555555),
    inversePrimary = Color(0xFF5A5F66),
    background = Color(0xFF0E0E0F),
    onBackground = Color(0xFFE6E5E7),
    surfaceVariant = Color(0xFF252628),
)

/** The web theme, which previews also use: the neutral web colors, light or dark. */
@Composable
internal fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        darkTheme -> WebDarkColorScheme
        else -> WebLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content,
    )
}
