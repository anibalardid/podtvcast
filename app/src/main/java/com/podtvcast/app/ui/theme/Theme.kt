package com.podtvcast.app.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Typography
import androidx.tv.material3.darkColorScheme
import androidx.tv.material3.lightColorScheme
import com.podtvcast.app.data.ThemeMode

// ---------------------------------------------------------------------------
// Palette — from docs/PRODUCT_DESIGN/02-visual-language.md, with a neutral TV-safe light variant.
// ---------------------------------------------------------------------------
object PodTvColors {
    val Background = Color(0xFF09090B)
    val Sidebar = Color(0xFF0D0E12)
    val Surface = Color(0xFF111217)
    val Card = Color(0xFF16181D)
    val CardHover = Color(0xFF20242B)
    val CardActive = Color(0xFF252A33)

    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFB8BCC7)
    val TextTertiary = Color(0xFF7B808B)
    val TextDisabled = Color(0xFF555A64)

    val Accent = Color(0xFF8B5CF6)
    val AccentHover = Color(0xFFA78BFA)
    val AccentPressed = Color(0xFF7C3AED)
    val AccentSoft = Color(0x2E8B5CF6) // rgba(139,92,246,0.18)
    val FocusRing = Color(0xFFA78BFA)

    val ButtonPrimaryBg = Color(0xFFFFFFFF)
    val ButtonPrimaryText = Color(0xFF09090B)
    val ButtonSecondaryBg = Color(0x148CFFFFFF) // rgba(255,255,255,0.08)
    val ButtonSecondaryBorder = Color(0x24FFFFFF) // rgba(255,255,255,0.14)

    val Separator = Color(0x0FFFFFFF)  // rgba(255,255,255,0.06)
    val SeparatorStrong = Color(0x1FFFFFFF) // rgba(255,255,255,0.12)

    val Error = Color(0xFFEF4444)
    val Warning = Color(0xFFF59E0B)
    val Success = Color(0xFF22C55E)

    val LightBackground = Color(0xFFF7F7FA)
    val LightSidebar = Color(0xFFEDEDF2)
    val LightSurface = Color(0xFFFFFFFF)
    val LightCard = Color(0xFFF0F0F5)
    val LightCardHover = Color(0xFFE5E1F5)
    val LightCardActive = Color(0xFFDCD5F1)
    val LightTextPrimary = Color(0xFF17151D)
    val LightTextSecondary = Color(0xFF4C4857)
    val LightTextTertiary = Color(0xFF676273)
    val LightTextDisabled = Color(0xFF9893A3)
    val LightAccent = Color(0xFF6D28D9)
    val LightAccentHover = Color(0xFF5B21B6)
    val LightAccentPressed = Color(0xFF4C1D95)
    val LightAccentSoft = Color(0xFFE9DFFF)
    val LightFocusRing = Color(0xFF5B21B6)
    val LightButtonSecondaryBg = Color(0xFFE9E7EF)
    val LightButtonSecondaryBorder = Color(0xFFC9C5D3)
    val LightSeparator = Color(0xFFDAD7E2)
    val LightSeparatorStrong = Color(0xFFBCB7C8)
}

// ---------------------------------------------------------------------------
// Extended UI palette exposed via CompositionLocal so components can read the
// full spec (cards, sidebar, chips) that the material colorScheme can't hold.
// ---------------------------------------------------------------------------
data class PodTvExtendedColors(
    val sidebar: Color = PodTvColors.Sidebar,
    val card: Color = PodTvColors.Card,
    val cardHover: Color = PodTvColors.CardHover,
    val cardActive: Color = PodTvColors.CardActive,
    val textSecondary: Color = PodTvColors.TextSecondary,
    val textTertiary: Color = PodTvColors.TextTertiary,
    val textDisabled: Color = PodTvColors.TextDisabled,
    val accent: Color = PodTvColors.Accent,
    val accentHover: Color = PodTvColors.AccentHover,
    val accentPressed: Color = PodTvColors.AccentPressed,
    val accentSoft: Color = PodTvColors.AccentSoft,
    val focusRing: Color = PodTvColors.FocusRing,
    val buttonSecondaryBg: Color = PodTvColors.ButtonSecondaryBg,
    val buttonSecondaryBorder: Color = PodTvColors.ButtonSecondaryBorder,
    val separator: Color = PodTvColors.Separator,
    val separatorStrong: Color = PodTvColors.SeparatorStrong,
    val success: Color = PodTvColors.Success,
    val primaryText: Color = PodTvColors.TextPrimary,
    val overlayScrim: Color = Color.Black.copy(alpha = 0.55f),
    val overlayText: Color = Color.White,
)

val LocalPodTvColors = staticCompositionLocalOf { PodTvExtendedColors() }

// ---------------------------------------------------------------------------
// Typography — mapped from docs/PRODUCT_DESIGN/02-visual-language.md.
// Letter spacing is 0 everywhere; sizes are fixed (not viewport-scaled).
// ---------------------------------------------------------------------------
val PodTvTypography = Typography(
    displayLarge = TextStyle(fontSize = 30.sp, fontWeight = FontWeight.Bold, lineHeight = 34.sp),
    displayMedium = TextStyle(fontSize = 26.sp, fontWeight = FontWeight.Bold, lineHeight = 30.sp),
    displaySmall = TextStyle(fontSize = 23.sp, fontWeight = FontWeight.Bold, lineHeight = 27.sp),
    headlineLarge = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold, lineHeight = 26.sp),
    headlineMedium = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold, lineHeight = 22.sp),
    headlineSmall = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold, lineHeight = 20.sp),
    titleLarge = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold, lineHeight = 18.sp),
    titleMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.SemiBold, lineHeight = 16.sp),
    titleSmall = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.SemiBold, lineHeight = 15.sp),
    bodyLarge = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Normal, lineHeight = 14.sp),
    bodyMedium = TextStyle(fontSize = 9.sp, fontWeight = FontWeight.Normal, lineHeight = 13.sp),
    bodySmall = TextStyle(fontSize = 8.sp, fontWeight = FontWeight.Normal, lineHeight = 11.sp),
    labelLarge = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.SemiBold, lineHeight = 13.sp),
    labelMedium = TextStyle(fontSize = 9.sp, fontWeight = FontWeight.Medium, lineHeight = 12.sp),
    labelSmall = TextStyle(fontSize = 8.sp, fontWeight = FontWeight.Medium, lineHeight = 11.sp),
)

// ---------------------------------------------------------------------------
// Material color schemes mapped to the spec.
// ---------------------------------------------------------------------------
val DarkColorScheme = darkColorScheme(
    primary = PodTvColors.Accent,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = PodTvColors.AccentSoft,
    onPrimaryContainer = PodTvColors.AccentHover,
    secondary = PodTvColors.AccentHover,
    onSecondary = Color(0xFF09090B),
    secondaryContainer = PodTvColors.AccentSoft,
    onSecondaryContainer = PodTvColors.AccentHover,
    background = PodTvColors.Background,
    onBackground = PodTvColors.TextPrimary,
    surface = PodTvColors.Surface,
    onSurface = PodTvColors.TextPrimary,
    surfaceVariant = PodTvColors.Card,
    onSurfaceVariant = PodTvColors.TextSecondary,
    error = PodTvColors.Error,
    onError = Color(0xFFFFFFFF),
)

val LightColorScheme = lightColorScheme(
    primary = PodTvColors.LightAccent,
    onPrimary = Color.White,
    primaryContainer = PodTvColors.LightAccentSoft,
    onPrimaryContainer = PodTvColors.LightAccentPressed,
    secondary = PodTvColors.LightAccentHover,
    onSecondary = Color.White,
    secondaryContainer = PodTvColors.LightAccentSoft,
    onSecondaryContainer = PodTvColors.LightAccentPressed,
    background = PodTvColors.LightBackground,
    onBackground = PodTvColors.LightTextPrimary,
    surface = PodTvColors.LightSurface,
    onSurface = PodTvColors.LightTextPrimary,
    surfaceVariant = PodTvColors.LightCard,
    onSurfaceVariant = PodTvColors.LightTextSecondary,
    error = PodTvColors.Error,
    onError = Color.White,
)

private fun extendedColors(isDark: Boolean) = if (isDark) {
    PodTvExtendedColors()
} else {
    PodTvExtendedColors(
        sidebar = PodTvColors.LightSidebar,
        card = PodTvColors.LightCard,
        cardHover = PodTvColors.LightCardHover,
        cardActive = PodTvColors.LightCardActive,
        textSecondary = PodTvColors.LightTextSecondary,
        textTertiary = PodTvColors.LightTextTertiary,
        textDisabled = PodTvColors.LightTextDisabled,
        accent = PodTvColors.LightAccent,
        accentHover = PodTvColors.LightAccentHover,
        accentPressed = PodTvColors.LightAccentPressed,
        accentSoft = PodTvColors.LightAccentSoft,
        focusRing = PodTvColors.LightFocusRing,
        buttonSecondaryBg = PodTvColors.LightButtonSecondaryBg,
        buttonSecondaryBorder = PodTvColors.LightButtonSecondaryBorder,
        separator = PodTvColors.LightSeparator,
        separatorStrong = PodTvColors.LightSeparatorStrong,
        primaryText = PodTvColors.LightTextPrimary,
        overlayScrim = Color.Black.copy(alpha = 0.38f),
        overlayText = Color.White,
    )
}

@androidx.compose.runtime.Composable
fun PodTvTheme(
    themeMode: ThemeMode,
    content: @androidx.compose.runtime.Composable () -> Unit
) {
    val isDark = themeMode.resolvesToDark(isSystemInDarkTheme())
    androidx.compose.runtime.CompositionLocalProvider(LocalPodTvColors provides extendedColors(isDark)) {
        MaterialTheme(
            colorScheme = if (isDark) DarkColorScheme else LightColorScheme,
            typography = PodTvTypography,
            content = content
        )
    }
}
