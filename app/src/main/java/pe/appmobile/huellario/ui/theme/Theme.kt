package pe.appmobile.huellario.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val EsquemaClaro = lightColorScheme(
    primary = VerdeBosque,
    onPrimary = Color.White,
    secondary = MoradoFlor,
    onSecondary = Color.White,
    tertiary = NaranjaAtardecer,
    onTertiary = VerdeNegro,
    background = BlancoNeblina,
    onBackground = VerdeNegro,
    surface = BlancoNeblina,
    onSurface = VerdeNegro,
    error = ErrorClaro,
    onError = Color.White,
)

private val EsquemaOscuro = darkColorScheme(
    primary = VerdeBosque,
    onPrimary = Color.White,
    secondary = MoradoFlor,
    onSecondary = Color.White,
    tertiary = NaranjaAtardecer,
    onTertiary = VerdeNegro,
    background = VerdeNegro,
    onBackground = BlancoNeblina,
    surface = VerdeNegro,
    onSurface = BlancoNeblina,
    error = ErrorOscuro,
    onError = VerdeNegro,
)

@Composable
fun HuellarioTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) EsquemaOscuro else EsquemaClaro,
        typography = HuellarioTypography,
        content = content,
    )
}
