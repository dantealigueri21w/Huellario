package pe.appmobile.huellario.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import pe.appmobile.huellario.R

enum class PoseWayra(val recurso: Int) {
    SALUDO(R.drawable.wayra_saludo),
    SENALANDO(R.drawable.wayra_senalando),
    SENTADO_ACTIVO(R.drawable.wayra_sentado_activo),
    SENTADO_QUIETO(R.drawable.wayra_sentado_quieto),
    CORRIENDO(R.drawable.wayra_corriendo),
    DE_PIE(R.drawable.wayra_de_pie),
    OLFATEANDO(R.drawable.wayra_olfateando),
}

/**
 * Wayra respirando (sección 5.6 del maestro: vitalidad pasiva, ningún elemento protagonista
 * queda del todo quieto). Tocarlo pide una pista de una sola frase (sección 5.8: ayuda a pedido,
 * nunca la respuesta), no un tutorial ni un texto fijo que se vuelve invisible.
 */
@Composable
fun WayraGuia(
    pose: PoseWayra,
    contentDescriptionBase: String,
    modifier: Modifier = Modifier,
    textoAyuda: String? = null,
) {
    val respiracion = rememberInfiniteTransition(label = "respiracion")
    val escala by respiracion.animateFloat(
        initialValue = 1f,
        targetValue = 1.035f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "escalaRespiracion",
    )
    var mostrarAyuda by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Image(
            painter = painterResource(pose.recurso),
            contentDescription = contentDescriptionBase,
            modifier = Modifier
                .size(120.dp)
                .scale(escala)
                .clickable(enabled = textoAyuda != null) { mostrarAyuda = !mostrarAyuda }
                .semantics { contentDescription = contentDescriptionBase },
        )
        if (textoAyuda != null) {
            AnimatedVisibility(visible = mostrarAyuda) {
                Box(
                    modifier = Modifier
                        .widthIn(max = 220.dp)
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
                        .padding(12.dp),
                ) {
                    Text(textoAyuda, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}
