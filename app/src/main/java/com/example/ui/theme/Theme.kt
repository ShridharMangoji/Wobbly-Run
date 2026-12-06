package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val WobblyColorScheme = darkColorScheme(
    primary = PlayOrangeTop,
    onPrimary = Color.White,
    secondary = ActionGreenTop,
    onSecondary = Color.White,
    tertiary = NavPurpleTop,
    onTertiary = Color.White,
    background = DeepRoyalBlue,
    onBackground = OnDarkText,
    surface = PanelBlueBg,
    onSurface = OnDarkText,
    surfaceVariant = Color(0xFF1B45A8),
    onSurfaceVariant = MutedBlueText,
    outline = PanelBlueBorder,
    error = RibbonRedTop,
    onError = Color.White
)

@Composable
fun WobblyRunTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = WobblyColorScheme,
        typography = Typography,
        content = content
    )
}
