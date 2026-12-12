package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier

private val LightColorScheme = lightColorScheme(
    primary = KobitanjoliLightPrimary,
    secondary = KobitanjoliLightSecondary,
    tertiary = SoftCaramel,
    background = KobitanjoliLightBackground,
    surface = KobitanjoliLightSurface,
    surfaceVariant = KobitanjoliLightSurfaceVariant,
    onPrimary = KobitanjoliLightBackground,
    onSecondary = KobitanjoliLightBackground,
    onBackground = KobitanjoliLightTextPrimary,
    onSurface = KobitanjoliLightTextPrimary,
    onSurfaceVariant = KobitanjoliLightTextSecondary,
    outline = GlassBorderLight
)

private val DarkColorScheme = darkColorScheme(
    primary = KobitanjoliDarkPrimary,
    secondary = KobitanjoliDarkSecondary,
    tertiary = SoftCaramel,
    background = KobitanjoliDarkBackground,
    surface = KobitanjoliDarkSurface,
    surfaceVariant = KobitanjoliDarkSurfaceVariant,
    onPrimary = KobitanjoliDarkBackground,
    onSecondary = KobitanjoliDarkBackground,
    onBackground = KobitanjoliDarkTextPrimary,
    onSurface = KobitanjoliDarkTextPrimary,
    onSurfaceVariant = KobitanjoliDarkTextSecondary,
    outline = GlassBorderDark
)

@Composable
fun KobitanjoliTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(
        LocalSpacing provides Spacing()
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = Shapes
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = colorScheme.background,
                contentColor = colorScheme.onBackground,
                content = content
            )
        }
    }
}
