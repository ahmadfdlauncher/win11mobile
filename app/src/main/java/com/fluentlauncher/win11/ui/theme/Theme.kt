package com.fluentlauncher.win11.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val FluentFontFamily = FontFamily.SansSerif

private val FluentTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FluentFontFamily,
        fontWeight = FontWeight.Light,
        fontSize = 30.sp,
        letterSpacing = (-0.5).sp
    ),
    titleLarge = TextStyle(
        fontFamily = FluentFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FluentFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FluentFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FluentFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FluentFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp
    )
)

@Composable
fun Win11FluentTheme(
    darkGlass: Boolean,
    accentColor: Color,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkGlass) {
        darkColorScheme(
            primary = accentColor,
            onPrimary = Color.White,
            surface = Color(0xFF1A1F2B),
            onSurface = Color(0xFFF5F8FF),
            onSurfaceVariant = Color(0xB8E6EEFF),
            background = Color(0xFF0A0F1A),
            onBackground = Color.White
        )
    } else {
        lightColorScheme(
            primary = accentColor,
            onPrimary = Color.White,
            surface = Color(0xFFF4F8FF),
            onSurface = Color(0xFF141821),
            onSurfaceVariant = Color(0xB8202634),
            background = Color(0xFFE5EEFA),
            onBackground = Color(0xFF141821)
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = FluentTypography,
        content = content
    )
}
