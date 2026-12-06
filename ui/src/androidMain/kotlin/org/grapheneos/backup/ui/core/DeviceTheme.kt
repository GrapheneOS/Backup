package org.grapheneos.backup.ui.core

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.DeviceFontFamilyName
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

private val RobotoFlex = DeviceFontFamilyName("roboto-flex")

/** The weight the design gives the emphasized display and headline styles. */
private val EmphasizedFontWeight = FontWeight(560)

@Composable
internal fun DeviceTheme(
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colors = when {
        isSystemInDarkTheme() -> dynamicDarkColorScheme(context)
        else -> dynamicLightColorScheme(context)
    }

    val typography = remember {
        deviceTypography()
    }

    MaterialExpressiveTheme(
        colorScheme = colors,
        typography = typography,
        content = content,
    )
}

/** The expressive type scale in Roboto Flex, with the emphasized styles of the design. */
private fun deviceTypography(): Typography {
    val scale = Typography(
        fontFamily = FontFamily(
            Font(familyName = RobotoFlex, weight = FontWeight.Normal),
            Font(familyName = RobotoFlex, weight = FontWeight.Medium),
            Font(familyName = RobotoFlex, weight = EmphasizedFontWeight),
        ),
    )

    return scale.copy(
        displayMediumEmphasized = scale.displayMediumEmphasized.copy(
            fontWeight = EmphasizedFontWeight,
        ),
        displaySmallEmphasized = scale.displaySmallEmphasized.copy(
            fontWeight = EmphasizedFontWeight,
        ),
        headlineLargeEmphasized = scale.headlineLargeEmphasized.copy(
            fontWeight = EmphasizedFontWeight,
        ),
        headlineMediumEmphasized = scale.headlineMediumEmphasized.copy(
            fontWeight = EmphasizedFontWeight,
        ),
    )
}
