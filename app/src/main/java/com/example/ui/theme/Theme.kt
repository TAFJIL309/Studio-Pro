package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = NeonPurple,
    onPrimary = Color.White,
    secondary = ElectricBlue,
    onSecondary = Color.Black,
    tertiary = VividMagenta,
    onTertiary = Color.White,
    background = ObsidianBlack,
    onBackground = SolidWhite,
    surface = CharcoalGray,
    onSurface = SolidWhite,
    surfaceVariant = SurfaceGray,
    onSurfaceVariant = TextSecondary,
    outline = BorderGray
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force premium dark theme by default for professional photo editor
    content: @Composable () -> Unit
) {
    // We enforce the premium Dark Color Scheme to deliver that professional high-contrast dark room look
    val colorScheme = DarkColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
