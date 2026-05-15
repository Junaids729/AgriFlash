package com.example.agriflash.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Explicitly importing colors from the same package to resolve reference issues
import com.example.agriflash.ui.theme.DeepEmeraldLight
import com.example.agriflash.ui.theme.EarthBrownLight
import com.example.agriflash.ui.theme.DarkGrey
import com.example.agriflash.ui.theme.SlateGray
import com.example.agriflash.ui.theme.OffWhite
import com.example.agriflash.ui.theme.NaturalGreen
import com.example.agriflash.ui.theme.EarthBrown
import com.example.agriflash.ui.theme.Cream

private val DarkColorScheme = darkColorScheme(
    primary = DeepEmeraldLight,
    secondary = EarthBrownLight,
    background = DarkGrey,
    surface = SlateGray,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = OffWhite,
    onSurface = OffWhite
)

private val LightColorScheme = lightColorScheme(
    primary = NaturalGreen,
    secondary = EarthBrown,
    background = OffWhite,
    surface = Cream,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color.Black,
    onSurface = Color.Black,
    surfaceVariant = Cream
)

@Composable
fun AgriFLASHTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
