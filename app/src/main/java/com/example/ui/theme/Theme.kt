package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class FridgeExtendedColors(
    val okBg: Color,
    val okFg: Color,
    val soonBg: Color,
    val soonFg: Color,
    val lateBg: Color,
    val lateFg: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val noticeBg: Color,
    val dangerButtonBg: Color,
    val secondaryButtonBg: Color,
    val secondaryButtonFg: Color,
    val cardBorder: Color,
    val isDark: Boolean
)

val LocalFridgeColors = staticCompositionLocalOf {
    FridgeExtendedColors(
        okBg = StatusOkBg,
        okFg = StatusOkText,
        soonBg = StatusSoonBg,
        soonFg = StatusSoonText,
        lateBg = StatusLateBg,
        lateFg = StatusLateText,
        heroStart = OceanBlueDeep,
        heroEnd = OceanBlueBright,
        noticeBg = Color(0xFFF0F6F9),
        dangerButtonBg = StatusLateBg,
        secondaryButtonBg = SecondaryBtnBg,
        secondaryButtonFg = SecondaryBtnInk,
        cardBorder = SoftLine,
        isDark = false
    )
}

private val LightColors = lightColorScheme(
    primary = OceanBlue,
    onPrimary = PureWhite,
    primaryContainer = SkyContainer,
    onPrimaryContainer = OceanBlueDeep,
    secondary = SecondaryBtnInk,
    onSecondary = PureWhite,
    secondaryContainer = SoftChipBg,
    onSecondaryContainer = SoftChipInk,
    tertiary = StatusOkText,
    onTertiary = PureWhite,
    tertiaryContainer = StatusOkBg,
    onTertiaryContainer = StatusOkText,
    error = StatusLateText,
    onError = PureWhite,
    errorContainer = StatusLateBg,
    onErrorContainer = StatusLateText,
    background = CoolCanvas,
    onBackground = DeepInk,
    surface = PureWhite,
    onSurface = DeepInk,
    surfaceVariant = Color(0xFFEAF2F5),
    onSurfaceVariant = MutedSlate,
    outline = FieldBorder,
    outlineVariant = SoftLine
)

private val DarkColors = darkColorScheme(
    primary = AquaLight,
    onPrimary = Color(0xFF062736),
    primaryContainer = AquaContainerDark,
    onPrimaryContainer = Color(0xFFC9ECFA),
    secondary = Color(0xFF9AC0D1),
    onSecondary = Color(0xFF0C2430),
    secondaryContainer = DarkSurfaceElevated,
    onSecondaryContainer = DarkInk,
    tertiary = StatusOkTextDark,
    onTertiary = Color(0xFF052E1A),
    tertiaryContainer = StatusOkBgDark,
    onTertiaryContainer = StatusOkTextDark,
    error = StatusLateTextDark,
    onError = Color(0xFF3E0808),
    errorContainer = StatusLateBgDark,
    onErrorContainer = StatusLateTextDark,
    background = DarkCanvas,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkMuted,
    outline = Color(0xFF36596B),
    outlineVariant = DarkLine
)

private val FridgeShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun FridgeSmartTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    val extendedColors = if (darkTheme) {
        FridgeExtendedColors(
            okBg = StatusOkBgDark,
            okFg = StatusOkTextDark,
            soonBg = StatusSoonBgDark,
            soonFg = StatusSoonTextDark,
            lateBg = StatusLateBgDark,
            lateFg = StatusLateTextDark,
            heroStart = Color(0xFF0A4360),
            heroEnd = Color(0xFF137396),
            noticeBg = DarkSurfaceElevated,
            dangerButtonBg = StatusLateBgDark,
            secondaryButtonBg = DarkSurfaceElevated,
            secondaryButtonFg = DarkInk,
            cardBorder = DarkLine,
            isDark = true
        )
    } else {
        FridgeExtendedColors(
            okBg = StatusOkBg,
            okFg = StatusOkText,
            soonBg = StatusSoonBg,
            soonFg = StatusSoonText,
            lateBg = StatusLateBg,
            lateFg = StatusLateText,
            heroStart = OceanBlueDeep,
            heroEnd = OceanBlueBright,
            noticeBg = Color(0xFFF0F6F9),
            dangerButtonBg = StatusLateBg,
            secondaryButtonBg = SecondaryBtnBg,
            secondaryButtonFg = SecondaryBtnInk,
            cardBorder = SoftLine,
            isDark = false
        )
    }

    CompositionLocalProvider(LocalFridgeColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = FridgeTypography,
            shapes = FridgeShapes,
            content = content
        )
    }
}
