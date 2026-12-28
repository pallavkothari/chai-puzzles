package com.chaipuzzles.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.chaipuzzles.app.model.ThemePreference

@Immutable
data class ChaiPalette(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val ink: Color,
    val mutedInk: Color,
    val hairline: Color,
    val accent: Color,
    val whatsApp: Color,
    val success: Color,
    val warning: Color,
    val error: Color,
    val errorSoft: Color,
    val keyBg: Color,
    val keyText: Color,
    val wordAbsent: Color,
    val wordPresent: Color,
    val wordCorrect: Color,
    val connYellow: Color,
    val connGreen: Color,
    val connBlue: Color,
    val connPurple: Color,
    val connInk: Color,
    val queensRegions: List<Color>,
    val queensRegionBorder: Color,
)

private val LightChaiPalette = ChaiPalette(
    isDark = false,
    background = Color(0xFFFAF8F4),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFF2EDE4),
    ink = Color(0xFF1A1917),
    mutedInk = Color(0xFF6E6960),
    hairline = Color(0xFFE2DDD3),
    accent = Color(0xFFC85A32),
    whatsApp = Color(0xFF1F9D55),
    success = Color(0xFF4A8B4F),
    warning = Color(0xFFD48A28),
    error = Color(0xFFC83E37),
    errorSoft = Color(0xFFFCE8E6),
    keyBg = Color(0xFFE7E2D8),
    keyText = Color(0xFF1A1917),
    wordAbsent = Color(0xFF787C7E),
    wordPresent = Color(0xFFC9B458),
    wordCorrect = Color(0xFF538D4E),
    connYellow = Color(0xFFF9DF6D),
    connGreen = Color(0xFFA0C35A),
    connBlue = Color(0xFFB0C4EF),
    connPurple = Color(0xFFBA81C5),
    connInk = Color(0xFF1A1917),
    queensRegions = listOf(
        Color(0xFFCBB6E8), // lavender plum
        Color(0xFFB2D4F0), // soft sky
        Color(0xFFBCE0B6), // sage mint
        Color(0xFFFBE29F), // warm butter
        Color(0xFFF7C59F), // apricot peach
        Color(0xFFF2B6B6), // dusty rose
        Color(0xFFA8DCD9), // seafoam
        Color(0xFFE3D2B6), // warm sand
    ),
    queensRegionBorder = Color(0xFF2B2824),
)

private val DarkChaiPalette = ChaiPalette(
    isDark = true,
    background = Color(0xFF141311),
    surface = Color(0xFF1E1C19),
    surfaceVariant = Color(0xFF282520),
    ink = Color(0xFFF5F1E9),
    mutedInk = Color(0xFFA59F94),
    hairline = Color(0xFF35322C),
    accent = Color(0xFFE07A54),
    whatsApp = Color(0xFF25B864),
    success = Color(0xFF66A86B),
    warning = Color(0xFFE8A443),
    error = Color(0xFFEB6B65),
    errorSoft = Color(0xFF3D211F),
    keyBg = Color(0xFF38342E),
    keyText = Color(0xFFF5F1E9),
    wordAbsent = Color(0xFF474540),
    wordPresent = Color(0xFFB59F3B),
    wordCorrect = Color(0xFF538D4E),
    connYellow = Color(0xFFE6C84F),
    connGreen = Color(0xFF8FB44D),
    connBlue = Color(0xFF8FAEE6),
    connPurple = Color(0xFFA96EB8),
    connInk = Color(0xFF141311),
    queensRegions = listOf(
        Color(0xFF5B4A73), // deep lavender
        Color(0xFF3E5E7A), // dusk blue
        Color(0xFF446B48), // moss sage
        Color(0xFF7D6B36), // warm ochre
        Color(0xFF7D5338), // spiced peach
        Color(0xFF78444A), // muted rose
        Color(0xFF386868), // deep teal
        Color(0xFF6A5E4B), // toasted sand
    ),
    queensRegionBorder = Color(0xFF11100E),
)

val LocalChaiPalette = staticCompositionLocalOf { LightChaiPalette }

private val EditorialTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.5).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.3).sp,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 25.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp,
    ),
)

@Composable
fun ChaiPuzzlesTheme(
    themePreference: ThemePreference = ThemePreference.SYSTEM,
    content: @Composable () -> Unit,
) {
    val useDark = when (themePreference) {
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }
    val palette = if (useDark) DarkChaiPalette else LightChaiPalette

    val colorScheme = if (useDark) {
        darkColorScheme(
            primary = palette.accent,
            background = palette.background,
            surface = palette.surface,
            surfaceVariant = palette.surfaceVariant,
            onBackground = palette.ink,
            onSurface = palette.ink,
            onSurfaceVariant = palette.mutedInk,
            outline = palette.hairline,
            error = palette.error,
        )
    } else {
        lightColorScheme(
            primary = palette.accent,
            background = palette.background,
            surface = palette.surface,
            surfaceVariant = palette.surfaceVariant,
            onBackground = palette.ink,
            onSurface = palette.ink,
            onSurfaceVariant = palette.mutedInk,
            outline = palette.hairline,
            error = palette.error,
        )
    }

    CompositionLocalProvider(LocalChaiPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = EditorialTypography,
            content = content,
        )
    }
}
