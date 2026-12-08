package com.dinamite.lexlector.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

// Esquema de colores para el modo claro: azul marino + dorado sobre papel crema
private val LightColorScheme = lightColorScheme(
    primary = AzulMarino,
    onPrimary = PapelBlanco,
    primaryContainer = AzulMarinoSuave,
    onPrimaryContainer = AzulMarino,
    secondary = Dorado,
    onSecondary = AzulMarino,
    secondaryContainer = DoradoSuave,
    onSecondaryContainer = AzulMarino,
    tertiary = Dorado,
    onTertiary = AzulMarino,
    background = PapelCrema,
    onBackground = TintaOscura,
    surface = PapelBlanco,
    onSurface = TintaOscura,
    surfaceVariant = PapelVariante,
    onSurfaceVariant = TintaGris,
    outline = BordeArena,
    outlineVariant = BordeArenaSuave,
    error = RojoError
)

// Esquema de colores para el modo oscuro: dorado brillante sobre azul noche
private val DarkColorScheme = darkColorScheme(
    primary = DoradoBrillante,
    onPrimary = NocheProfunda,
    primaryContainer = NocheVariante,
    onPrimaryContainer = DoradoBrillante,
    secondary = DoradoNoche,
    onSecondary = NocheProfunda,
    secondaryContainer = NocheVariante,
    onSecondaryContainer = PapelNoche,
    tertiary = DoradoBrillante,
    onTertiary = NocheProfunda,
    background = NocheProfunda,
    onBackground = PapelNoche,
    surface = NocheSuperficie,
    onSurface = PapelNoche,
    surfaceVariant = NocheVariante,
    onSurfaceVariant = GrisNoche,
    outline = BordeNoche,
    outlineVariant = BordeNoche,
    error = RojoErrorNoche
)

// Formas redondeadas coherentes para tarjetas, botones y campos
private val LexShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp)
)

@Composable
fun LexLectorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    // Ajusta el color de los íconos de la barra de estado (hora, batería) según el tema
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val controlador = WindowCompat.getInsetsController(window, view)
            controlador.isAppearanceLightStatusBars = !darkTheme
            controlador.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = LexShapes,
        content = content
    )
}
