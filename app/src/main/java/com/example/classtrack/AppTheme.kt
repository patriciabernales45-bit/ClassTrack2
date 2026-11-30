package com.example.classtrack

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ----- the colors of the Figma design -----
val Cream = Color(0xFFF7F4EE)
val CardBg = Color(0xFFFAF8F4)
val Navy = Color(0xFF0D1B3F)
val Gold = Color(0xFFE5C46C)
val GoldLight = Color(0xFFFBF4DC)
val HeaderTan = Color(0xFFE8D5A0)
val TileBg = Color(0xFFE9E7E3)
val Blue = Color(0xFF2D4E7C)
val Pink = Color(0xFFE8B4B4)
val PinkText = Color(0xFFC0504D)
val SplashBg = Color(0xFF0B1029)
val Yellow = Color(0xFFF9C80E)
val PinBg = Color(0xFFF3EAD3)
val GrayIcon = Color(0xFFA9A59C)
val NowBg = Color(0xFFEFC4C4)
val NowText = Color(0xFFC95E5E)
val ChipBg = Color(0xFFE7EDF7)
val Cyan = Color(0xFF13B5CC)

/** One light theme for the whole app (the Figma design has no dark mode) */
@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(primary = Navy, onPrimary = Color.White, background = Cream, surface = Cream, onSurface = Color.Black),
        content = content
    )
}