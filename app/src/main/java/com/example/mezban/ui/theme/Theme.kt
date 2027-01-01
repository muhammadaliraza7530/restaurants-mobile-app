package com.example.mezban.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val MezbanColorScheme = lightColorScheme(
    primary = MezbanColors.Green,
    onPrimary = Color.White,
    primaryContainer = MezbanColors.GreenSoft,
    onPrimaryContainer = MezbanColors.Green,
    secondary = MezbanColors.Clay,
    onSecondary = Color.White,
    secondaryContainer = MezbanColors.ClaySoft,
    onSecondaryContainer = MezbanColors.Clay,
    tertiary = MezbanColors.Gold,
    onTertiary = Color.White,
    background = MezbanColors.Bg,
    onBackground = MezbanColors.Ink,
    surface = MezbanColors.Card,
    onSurface = MezbanColors.Ink,
    surfaceVariant = MezbanColors.Cream,
    onSurfaceVariant = MezbanColors.Sub,
    outline = MezbanColors.Line,
    outlineVariant = MezbanColors.Line,
)

private val MezbanShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

@Composable
fun MezbanTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MezbanColorScheme,
        typography = MezbanTypography,
        shapes = MezbanShapes,
        content = content,
    )
}
