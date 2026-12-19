
package com.diorb.nocturne.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val NocturneColorScheme = darkColorScheme(

    // Colores principales
    primary = Color(0xFFB8A1FF),
    onPrimary = Color(0xFF28164D),

    secondary = Color(0xFFAFA6C8),
    onSecondary = Color(0xFF292435),

    tertiary = Color(0xFFE4A6C7),
    onTertiary = Color(0xFF3D2033),

    // Fondos
    background = Color(0xFF0D0D12),
    onBackground = Color(0xFFF2EFF8),

    surface = Color(0xFF17171F),
    onSurface = Color(0xFFF2EFF8),

    // Superficies secundarias
    surfaceVariant = Color(0xFF252431),
    onSurfaceVariant = Color(0xFFB9B4C7),

    // Bordes y separadores
    outline = Color(0xFF484454)
)

@Composable
fun NocturneTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NocturneColorScheme,
        typography = Typography,
        content = content
    )
}
