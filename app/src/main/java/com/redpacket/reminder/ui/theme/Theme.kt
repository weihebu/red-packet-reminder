package com.redpacket.reminder.ui.theme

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Immutable
data class GlassPalette(
    val isDark: Boolean,
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val ambientOrbPrimary: Color,
    val ambientOrbSecondary: Color,
    val heroStart: Color,
    val heroMid: Color,
    val heroEnd: Color,
    val heroBorder: Color,
    val cardFill: Color,
    val cardBorder: Color,
    val cardBorderTop: Color,
    val cardBorderBottom: Color,
    val dividerColor: Color,
    val miniPillFill: Color,
    val miniPillBorder: Color,
    val navBarFill: Color,
    val navBarBorder: Color,
    val navPillFill: Color,
    val navPillBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    val warmGold: Color,
    val activeGreen: Color,
    val alertRed: Color
)

private val DarkGlassPalette = GlassPalette(
    isDark = true,
    bgTop = Color(0xFF0A0E19),
    bgMid = Color(0xFF111726),
    bgBottom = Color(0xFF0B0F1A),
    ambientOrbPrimary = Color(0xFF3A527A).copy(alpha = 0.28f),
    ambientOrbSecondary = Color(0xFF4B3F6B).copy(alpha = 0.20f),
    heroStart = Color(0xFF28344B).copy(alpha = 0.88f),
    heroMid = Color(0xFF1C2538).copy(alpha = 0.86f),
    heroEnd = Color(0xFF141B2B).copy(alpha = 0.90f),
    heroBorder = Color.White.copy(alpha = 0.20f),
    cardFill = Color(0xFF161D2E).copy(alpha = 0.72f),
    cardBorder = Color.White.copy(alpha = 0.12f),
    cardBorderTop = Color.White.copy(alpha = 0.18f),
    cardBorderBottom = Color.White.copy(alpha = 0.05f),
    dividerColor = Color.White.copy(alpha = 0.09f),
    miniPillFill = Color.White.copy(alpha = 0.09f),
    miniPillBorder = Color.White.copy(alpha = 0.15f),
    navBarFill = Color(0xFF101523).copy(alpha = 0.88f),
    navBarBorder = Color.White.copy(alpha = 0.14f),
    navPillFill = Color.White.copy(alpha = 0.14f),
    navPillBorder = Color.White.copy(alpha = 0.28f),
    textPrimary = Color(0xFFF3F6FC),
    textSecondary = Color(0xFF9AA7BD),
    accent = Color(0xFF7DD3FC),
    warmGold = Color(0xFFF2C97D),
    activeGreen = Color(0xFF4ADE80),
    alertRed = Color(0xFFFF6B6B)
)

private val LightGlassPalette = GlassPalette(
    isDark = false,
    bgTop = Color(0xFFE7EFF8),
    bgMid = Color(0xFFF3F7FC),
    bgBottom = Color(0xFFEBF1F8),
    ambientOrbPrimary = Color(0xFFB7D2F2).copy(alpha = 0.45f),
    ambientOrbSecondary = Color(0xFFF1DEC2).copy(alpha = 0.42f),
    heroStart = Color(0xFFFFFFFF).copy(alpha = 0.86f),
    heroMid = Color(0xFFEAF1FA).copy(alpha = 0.80f),
    heroEnd = Color(0xFFE0EAF6).copy(alpha = 0.84f),
    heroBorder = Color.White.copy(alpha = 0.95f),
    cardFill = Color.White.copy(alpha = 0.74f),
    cardBorder = Color.White.copy(alpha = 0.92f),
    cardBorderTop = Color.White.copy(alpha = 0.98f),
    cardBorderBottom = Color(0xFFCBD5E1).copy(alpha = 0.45f),
    dividerColor = Color(0xFF94A3B8).copy(alpha = 0.20f),
    miniPillFill = Color.White.copy(alpha = 0.76f),
    miniPillBorder = Color(0xFFCBD5E1).copy(alpha = 0.55f),
    navBarFill = Color.White.copy(alpha = 0.84f),
    navBarBorder = Color(0xFFCBD5E1).copy(alpha = 0.55f),
    navPillFill = Color(0xFFE2ECF8).copy(alpha = 0.92f),
    navPillBorder = Color.White.copy(alpha = 0.96f),
    textPrimary = Color(0xFF141C2B),
    textSecondary = Color(0xFF5D6B82),
    accent = Color(0xFF3B7DDD),
    warmGold = Color(0xFFC98D3B),
    activeGreen = Color(0xFF10B981),
    alertRed = Color(0xFFE5484D)
)

val LocalGlassPalette = staticCompositionLocalOf { DarkGlassPalette }

private val DarkMaterialScheme = darkColorScheme(
    primary = Color(0xFF7DD3FC),
    onPrimary = Color(0xFF0A1926),
    primaryContainer = Color(0xFF1D3550),
    onPrimaryContainer = Color(0xFFE0F2FE),
    secondary = Color(0xFFF2C97D),
    onSecondary = Color(0xFF2E1E05),
    background = Color(0xFF0A0E19),
    onBackground = Color(0xFFF3F6FC),
    surface = Color(0xFF141B2B),
    onSurface = Color(0xFFF3F6FC),
    surfaceVariant = Color(0xFF1E273B),
    onSurfaceVariant = Color(0xFF9AA7BD),
    outline = Color(0xFF334155),
    outlineVariant = Color(0xFF253047),
    error = Color(0xFFFF6B6B)
)

private val LightMaterialScheme = lightColorScheme(
    primary = Color(0xFF3B7DDD),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDCEAFE),
    onPrimaryContainer = Color(0xFF102A54),
    secondary = Color(0xFFC98D3B),
    onSecondary = Color(0xFFFFFFFF),
    background = Color(0xFFEDF3FA),
    onBackground = Color(0xFF141C2B),
    surface = Color(0xFFF8FAFD),
    onSurface = Color(0xFF141C2B),
    surfaceVariant = Color(0xFFE4ECF6),
    onSurfaceVariant = Color(0xFF5D6B82),
    outline = Color(0xFF94A3B8),
    outlineVariant = Color(0xFFCBD5E1),
    error = Color(0xFFE5484D)
)

private val GlassTypography = Typography(
    headlineMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.3).sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

@Composable
fun RedPacketReminderTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val glassPalette = if (darkTheme) DarkGlassPalette else LightGlassPalette
    val colorScheme = if (darkTheme) DarkMaterialScheme else LightMaterialScheme

    CompositionLocalProvider(LocalGlassPalette provides glassPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = GlassTypography,
            content = content
        )
    }
}
