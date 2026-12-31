package com.redpacket.reminder.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Morandi Terracotta & Oat White palette paired with Material Design 3 tonal surfaces.
 */
object MorandiPalette {
    val Terracotta = Color(0xFFA8544E)
    val SageGreen = Color(0xFF647F70)
    val WarmSand = Color(0xFF9E7B56)
    val MistBlue = Color(0xFF6D8299)
    val DustyPlum = Color(0xFF8C6D79)
}

private val MorandiLightColorScheme = lightColorScheme(
    primary = Color(0xFFA8544E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF3DDD9),
    onPrimaryContainer = Color(0xFF471B18),
    secondary = Color(0xFF647F70),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDCE6DF),
    onSecondaryContainer = Color(0xFF1F3429),
    tertiary = Color(0xFF9E7B56),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF0E3D3),
    onTertiaryContainer = Color(0xFF392713),
    background = Color(0xFFF7F3EE),
    onBackground = Color(0xFF231F1D),
    surface = Color(0xFFF7F3EE),
    onSurface = Color(0xFF231F1D),
    surfaceVariant = Color(0xFFEBE4DC),
    onSurfaceVariant = Color(0xFF635B56),
    surfaceContainerLowest = Color(0xFFFDFAF7),
    surfaceContainerLow = Color(0xFFF4EFE8),
    surfaceContainer = Color(0xFFEEE8E0),
    surfaceContainerHigh = Color(0xFFE7E0D7),
    surfaceContainerHighest = Color(0xFFE0D8CE),
    outline = Color(0xFF9B918A),
    outlineVariant = Color(0xFFDCD3C9),
    error = Color(0xFFB3403B),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B)
)

private val MorandiDarkColorScheme = darkColorScheme(
    primary = Color(0xFFE2A39D),
    onPrimary = Color(0xFF4B1D1A),
    primaryContainer = Color(0xFF6B2E2A),
    onPrimaryContainer = Color(0xFFFCE4E1),
    secondary = Color(0xFFA6C2B0),
    onSecondary = Color(0xFF1D3528),
    secondaryContainer = Color(0xFF344D3E),
    onSecondaryContainer = Color(0xFFDCE6DF),
    tertiary = Color(0xFFD9BA96),
    onTertiary = Color(0xFF3D2812),
    tertiaryContainer = Color(0xFF563E24),
    onTertiaryContainer = Color(0xFFF0E3D3),
    background = Color(0xFF171413),
    onBackground = Color(0xFFECE4DC),
    surface = Color(0xFF171413),
    onSurface = Color(0xFFECE4DC),
    surfaceVariant = Color(0xFF2D2724),
    onSurfaceVariant = Color(0xFFB5AAA2),
    surfaceContainerLowest = Color(0xFF120F0E),
    surfaceContainerLow = Color(0xFF1F1B19),
    surfaceContainer = Color(0xFF24201E),
    surfaceContainerHigh = Color(0xFF2E2926),
    surfaceContainerHighest = Color(0xFF393330),
    outline = Color(0xFF8C817A),
    outlineVariant = Color(0xFF433B37)
)

private val AppTypography = Typography(
    headlineLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.4).sp
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.2).sp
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
        fontWeight = FontWeight.Normal,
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
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> MorandiDarkColorScheme
        else -> MorandiLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
