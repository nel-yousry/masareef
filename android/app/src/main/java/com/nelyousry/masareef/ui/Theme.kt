package com.nelyousry.masareef.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Dark = darkColorScheme(
    primary = Color(0xFF2DD4A7),
    onPrimary = Color(0xFF04120D),
    primaryContainer = Color(0xFF11463A),
    onPrimaryContainer = Color(0xFFB7F5E4),
    secondary = Color(0xFF38BDF8),
    background = Color(0xFF0B0F14),
    onBackground = Color(0xFFE6EEF7),
    surface = Color(0xFF121821),
    onSurface = Color(0xFFE6EEF7),
    surfaceVariant = Color(0xFF1B232E),
    onSurfaceVariant = Color(0xFF9FB0C3),
    error = Color(0xFFFF6B7A)
)

private val Light = lightColorScheme(
    primary = Color(0xFF0F9D76),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCFF5E8),
    onPrimaryContainer = Color(0xFF04321F),
    secondary = Color(0xFF0B7BB5),
    background = Color(0xFFF4F7FB),
    onBackground = Color(0xFF10161E),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF10161E),
    surfaceVariant = Color(0xFFE7EDF4),
    onSurfaceVariant = Color(0xFF4A5A6B),
    error = Color(0xFFD92D48)
)

@Composable
fun MasareefTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (dark) Dark else Light, content = content)
}
