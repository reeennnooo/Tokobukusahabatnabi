package id.sahabatnabi.tokobuku.ui.theme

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

@Immutable
data class AksaraExtendedColors(
    val background: Color,
    val content: Color,
    val card: Color,
    val border: Color,
    val foreground: Color,
    val mutedForeground: Color,
    val placeholder: Color,
    val primary: Color,
    val primaryForeground: Color,
    val secondary: Color,
    val secondaryForeground: Color,
    val success: Color,
    val warning: Color,
    val error: Color
)

private val LightExtendedColors = AksaraExtendedColors(
    background = Color(0xFFFAF8F4),
    content = Color(0xFFF2EEE6),
    card = Color(0xFFFFFFFF),
    border = Color(0xFFE5DFD3),
    foreground = Color(0xFF1C1917),
    mutedForeground = Color(0xFF6B635B),
    placeholder = Color(0xFF9C948A),
    primary = Color(0xFF1F4E3D),
    primaryForeground = Color(0xFFFAF8F4),
    secondary = Color(0xFFEBE4D7),
    secondaryForeground = Color(0xFF292524),
    success = Color(0xFF15803D),
    warning = Color(0xFFB45309),
    error = Color(0xFFB91C1C)
)

private val DarkExtendedColors = AksaraExtendedColors(
    background = Color(0xFF141311),
    content = Color(0xFF1E1C19),
    card = Color(0xFF1A1916),
    border = Color(0xFF2E2B26),
    foreground = Color(0xFFF5F2EB),
    mutedForeground = Color(0xFFA8A095),
    placeholder = Color(0xFF736C63),
    primary = Color(0xFFD9A05B),
    primaryForeground = Color(0xFF141311),
    secondary = Color(0xFF2A2621),
    secondaryForeground = Color(0xFFF5F2EB),
    success = Color(0xFF4ADE80),
    warning = Color(0xFFFBBF24),
    error = Color(0xFFF87171)
)

val LocalAksaraColors = staticCompositionLocalOf { LightExtendedColors }

private val LightMaterialColors = lightColorScheme(
    primary = LightExtendedColors.primary,
    onPrimary = LightExtendedColors.primaryForeground,
    secondary = LightExtendedColors.secondary,
    onSecondary = LightExtendedColors.secondaryForeground,
    background = LightExtendedColors.background,
    onBackground = LightExtendedColors.foreground,
    surface = LightExtendedColors.card,
    onSurface = LightExtendedColors.foreground,
    surfaceVariant = LightExtendedColors.content,
    onSurfaceVariant = LightExtendedColors.mutedForeground,
    outline = LightExtendedColors.border,
    error = LightExtendedColors.error,
    onError = Color.White
)

private val DarkMaterialColors = darkColorScheme(
    primary = DarkExtendedColors.primary,
    onPrimary = DarkExtendedColors.primaryForeground,
    secondary = DarkExtendedColors.secondary,
    onSecondary = DarkExtendedColors.secondaryForeground,
    background = DarkExtendedColors.background,
    onBackground = DarkExtendedColors.foreground,
    surface = DarkExtendedColors.card,
    onSurface = DarkExtendedColors.foreground,
    surfaceVariant = DarkExtendedColors.content,
    onSurfaceVariant = DarkExtendedColors.mutedForeground,
    outline = DarkExtendedColors.border,
    error = DarkExtendedColors.error,
    onError = Color(0xFF141311)
)

val EditorialSerif = FontFamily.Serif

val AksaraTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = EditorialSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = EditorialSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleLarge = TextStyle(
        fontFamily = EditorialSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

object AksaraThemeTokens {
    val colors: AksaraExtendedColors
        @Composable get() = LocalAksaraColors.current
}

@Composable
fun AksaraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val extended = if (darkTheme) DarkExtendedColors else LightExtendedColors
    val scheme = if (darkTheme) DarkMaterialColors else LightMaterialColors

    CompositionLocalProvider(LocalAksaraColors provides extended) {
        MaterialTheme(
            colorScheme = scheme,
            typography = AksaraTypography,
            content = content
        )
    }
}

fun parseHexColor(hex: String, fallback: Color = Color(0xFF16324F)): Color {
    return try {
        val cleaned = hex.removePrefix("#")
        val value = cleaned.toLong(16)
        when (cleaned.length) {
            6 -> Color(0xFF000000L or value)
            8 -> Color(value)
            else -> fallback
        }
    } catch (_: Exception) {
        fallback
    }
}
