package com.redpacket.reminder.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val RedPrimary = Color(0xFFD92D20)
private val RedOnPrimary = Color(0xFFFFFFFF)
private val RedPrimaryContainer = Color(0xFFFFDAD6)
private val RedOnPrimaryContainer = Color(0xFF410002)

private val GoldSecondary = Color(0xFFB56B00)
private val GoldOnSecondary = Color(0xFFFFFFFF)
private val GoldSecondaryContainer = Color(0xFFFFE0B2)
private val GoldOnSecondaryContainer = Color(0xFF3A1F00)

private val LightColorScheme = lightColorScheme(
    primary = RedPrimary,
    onPrimary = RedOnPrimary,
    primaryContainer = RedPrimaryContainer,
    onPrimaryContainer = RedOnPrimaryContainer,
    secondary = GoldSecondary,
    onSecondary = GoldOnSecondary,
    secondaryContainer = GoldSecondaryContainer,
    onSecondaryContainer = GoldOnSecondaryContainer,
    background = Color(0xFFFFFBFA),
    surface = Color(0xFFFFFBFA),
    surfaceVariant = Color(0xFFF6ECEB)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFFF8A80),
    onPrimary = Color(0xFF690005),
    primaryContainer = Color(0xFF93000A),
    onPrimaryContainer = Color(0xFFFFDAD6),
    secondary = Color(0xFFFFCC80),
    onSecondary = Color(0xFF4E2A00),
    secondaryContainer = Color(0xFF6F3E00),
    onSecondaryContainer = Color(0xFFFFE0B2)
)

@Composable
fun RedPacketReminderTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        content = content
    )
}
