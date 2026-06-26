package com.example.notesapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val DarkColorScheme = darkColorScheme(
    primary = NotePurple,
    onPrimary = CardLight,
    primaryContainer = NotePurpleDark,
    background = SurfaceDark,
    onBackground = CardLight,
    surface = CardDark,
    onSurface = CardLight,
    surfaceVariant = CardDark,
    onSurfaceVariant = SubtleGray,
    outline = SubtleGray
)

private val LightColorScheme = lightColorScheme(
    primary = NotePurple,
    onPrimary = CardLight,
    primaryContainer = SurfaceLight,
    background = SurfaceLight,
    onBackground = SurfaceDark,
    surface = CardLight,
    onSurface = SurfaceDark,
    surfaceVariant = SurfaceLight,
    onSurfaceVariant = SubtleGray,
    outline = DividerColor
)

val NotesTypography = Typography(
    headlineLarge = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 28.sp, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 22.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 18.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = 15.sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    labelSmall = TextStyle(fontWeight = FontWeight.Medium, fontSize = 11.sp, letterSpacing = 0.5.sp)
)

@Composable
fun NotesAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = NotesTypography,
        content = content
    )
}
