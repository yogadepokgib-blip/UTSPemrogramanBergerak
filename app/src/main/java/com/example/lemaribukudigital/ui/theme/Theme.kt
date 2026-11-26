package com.example.lemaribukudigital.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Skema warna light: nuansa kertas krem + hijau pinus + aksen amber
private val LightColors = lightColorScheme(
    primary = PinusTerang, onPrimary = Color.White,
    primaryContainer = PinusContainerTerang, onPrimaryContainer = OnPinusContainerTerang,
    secondary = AmberTerang, onSecondary = Color.White,
    secondaryContainer = AmberContainerTerang, onSecondaryContainer = Color(0xFF2B1700),
    tertiary = UnguTerang,
    background = KertasTerang, onBackground = TeksTerang,
    surface = KartuTerang, onSurface = TeksTerang,
    surfaceVariant = VariantTerang, onSurfaceVariant = Color(0xFF4A473E)
)

// Skema warna dark: warna lebih cerah di atas latar gelap
private val DarkColors = darkColorScheme(
    primary = PinusGelap, onPrimary = OnPinusGelap,
    primaryContainer = PinusContainerGelap, onPrimaryContainer = OnPinusContainerGelap,
    secondary = AmberGelap, onSecondary = Color(0xFF3F2500),
    secondaryContainer = AmberContainerGelap, onSecondaryContainer = Color(0xFFFFDDB8),
    tertiary = UnguGelap,
    background = KertasGelap, onBackground = TeksGelap,
    surface = KartuGelap, onSurface = TeksGelap,
    surfaceVariant = VariantGelap, onSurfaceVariant = Color(0xFFC9C6BD)
)

// Bentuk: sudut membulat sesuai desain spek (16–24dp)
private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun LemariBukuTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
