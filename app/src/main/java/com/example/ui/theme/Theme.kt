package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val KatiharLightColorScheme = lightColorScheme(
    primary = KatiharRed,
    onPrimary = KatiharWhite,
    primaryContainer = Color(0xFFFFDAD9),
    onPrimaryContainer = KatiharRedDark,
    secondary = KatiharOrange,
    onSecondary = KatiharWhite,
    secondaryContainer = KatiharOrangeLight,
    onSecondaryContainer = Color(0xFF7A2E00),
    tertiary = VegGreen,
    onTertiary = KatiharWhite,
    background = KatiharCream,
    onBackground = KatiharInk,
    surface = KatiharWhite,
    onSurface = KatiharInk,
    surfaceVariant = KatiharSurfaceVariant,
    onSurfaceVariant = KatiharMuted,
    outline = KatiharBorder,
    error = NonVegCrimson,
    onError = KatiharWhite
)

private val KatiharDarkColorScheme = darkColorScheme(
    primary = KatiharRed,
    onPrimary = KatiharWhite,
    primaryContainer = Color(0xFF5C1118),
    onPrimaryContainer = Color(0xFFFFDAD9),
    secondary = KatiharOrange,
    onSecondary = KatiharWhite,
    secondaryContainer = Color(0xFF522100),
    onSecondaryContainer = KatiharOrangeLight,
    tertiary = VegGreen,
    onTertiary = KatiharWhite,
    background = DeepSlate,
    onBackground = Color(0xFFF5EFEA),
    surface = DarkSurface,
    onSurface = Color(0xFFF5EFEA),
    surfaceVariant = Color(0xFF2B2420),
    onSurfaceVariant = Color(0xFFC9BCB4),
    outline = Color(0xFF453B35),
    error = Color(0xFFFF6B6B),
    onError = DeepSlate
)

val KatiharShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KatiharFoodTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) KatiharDarkColorScheme else KatiharLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = KatiharTypography,
        shapes = KatiharShapes,
        content = content
    )
}
