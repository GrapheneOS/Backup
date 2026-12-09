package app.grapheneos.backup.ui.choose.screen

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.common.components.SmallActionHeight
import app.grapheneos.backup.ui.navigation.WindowLayout
import app.grapheneos.backup.ui.navigation.WindowWidthClass

@Immutable
internal data class ChooseArrangement(
    val headingBesideList: Boolean,
    val titleStyle: TextStyle,
    val textPadding: PaddingValues,
    val footerPadding: PaddingValues,
    val fullWidthAction: Boolean,
    val actionHeight: Dp,
)

internal fun chooseArrangementOf(
    layout: WindowLayout,
    typography: Typography,
): ChooseArrangement {
    return when (layout.widthClass) {
        WindowWidthClass.Compact -> {
            when (layout.short) {
                true -> shortOnePaneArrangement(typography = typography)
                false -> compactArrangement(typography = typography)
            }
        }

        WindowWidthClass.Medium -> {
            wideArrangement(
                typography = typography,
                textTop = 24.dp,
                footerBottom = 24.dp,
            )
        }

        WindowWidthClass.Expanded -> {
            when (layout.short) {
                true -> besideListArrangement(typography = typography)

                false -> {
                    wideArrangement(
                        typography = typography,
                        textTop = 72.dp,
                        footerBottom = 28.dp,
                    )
                }
            }
        }
    }
}

/** The problem has too little text for two panes, so it keeps to one in every window. */
internal fun inventoryFailedArrangementOf(
    layout: WindowLayout,
    typography: Typography,
): ChooseArrangement {
    return when (layout.short) {
        true -> {
            shortOnePaneArrangement(typography = typography)
                .copy(fullWidthAction = layout.widthClass == WindowWidthClass.Compact)
        }

        false -> {
            chooseArrangementOf(layout = layout, typography = typography)
                .copy(titleStyle = typography.headlineLargeEmphasized)
        }
    }
}

private fun compactArrangement(typography: Typography): ChooseArrangement {
    return ChooseArrangement(
        headingBesideList = false,
        titleStyle = typography.headlineLargeEmphasized,
        textPadding = PaddingValues(top = 72.dp, bottom = 16.dp),
        footerPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
        fullWidthAction = true,
        actionHeight = ButtonDefaults.MediumContainerHeight,
    )
}

private fun shortOnePaneArrangement(typography: Typography): ChooseArrangement {
    return ChooseArrangement(
        headingBesideList = false,
        titleStyle = typography.headlineSmallEmphasized,
        textPadding = PaddingValues(top = 8.dp, bottom = 16.dp),
        footerPadding = PaddingValues(top = 4.dp, bottom = 8.dp),
        fullWidthAction = true,
        actionHeight = SmallActionHeight,
    )
}

private fun wideArrangement(
    typography: Typography,
    textTop: Dp,
    footerBottom: Dp,
): ChooseArrangement {
    return ChooseArrangement(
        headingBesideList = false,
        titleStyle = typography.displaySmallEmphasized,
        textPadding = PaddingValues(top = textTop, bottom = 16.dp),
        footerPadding = PaddingValues(top = 12.dp, bottom = footerBottom),
        fullWidthAction = false,
        actionHeight = ButtonDefaults.MediumContainerHeight,
    )
}

private fun besideListArrangement(typography: Typography): ChooseArrangement {
    return ChooseArrangement(
        headingBesideList = true,
        titleStyle = typography.headlineMediumEmphasized,
        textPadding = PaddingValues(top = 8.dp),
        footerPadding = PaddingValues(top = 12.dp),
        fullWidthAction = false,
        actionHeight = SmallActionHeight,
    )
}
