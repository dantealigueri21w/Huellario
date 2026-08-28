package pe.appmobile.huellario.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import pe.appmobile.huellario.R
import pe.appmobile.huellario.data.repository.SenderoConProgreso
import pe.appmobile.huellario.ui.art.IconoSendero
import pe.appmobile.huellario.ui.components.PoseWayra
import pe.appmobile.huellario.ui.components.WayraGuia
import pe.appmobile.huellario.ui.theme.NaranjaAtardecer
import pe.appmobile.huellario.ui.theme.VerdeBosque
import pe.appmobile.huellario.ui.theme.VerdeNegro
import pe.appmobile.huellario.ui.viewmodel.HomeUiState

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onSenderoClick: (String) -> Unit,
    onHuellarioClick: () -> Unit,
    onPerfilClick: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        FondoMapaDeSenderos(modifier = Modifier.fillMaxSize())

        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Text(
                text = stringResource(R.string.home_titulo),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = stringResource(R.string.home_total_especies, uiState.totalEspeciesRegistradas),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(16.dp))

            if (!uiState.cargando) {
                FlowRow(
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    uiState.senderos.forEach { senderoConProgreso ->
                        MarcadorDeSendero(
                            senderoConProgreso = senderoConProgreso,
                            onClick = { onSenderoClick(senderoConProgreso.sendero.id) },
                        )
                    }
                }
            } else {
                Spacer(Modifier.weight(1f))
            }

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.SpaceBetween) {
                WayraGuia(
                    pose = PoseWayra.SENTADO_QUIETO,
                    contentDescriptionBase = stringResource(R.string.home_cd_wayra),
                    textoAyuda = stringResource(R.string.home_ayuda_wayra),
                )
                val perfilCdTexto = stringResource(R.string.home_cd_perfil)
                val huellarioCdTexto = stringResource(R.string.home_cd_huellario)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = onPerfilClick,
                        modifier = Modifier.size(56.dp).semantics { contentDescription = perfilCdTexto },
                    ) { Icon(Icons.Filled.Person, contentDescription = null) }
                    IconButton(
                        onClick = onHuellarioClick,
                        modifier = Modifier.size(56.dp).semantics { contentDescription = huellarioCdTexto },
                    ) { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) }
                }
            }
        }
    }
}

/**
 * Fondo propio del Home -- cubre el mapa de senderos, distinto de los fondos por sendero
 * (`ui/art/FondoSendero.kt`). Mismo tratamiento de luz cálida (sección 4.0 del maestro).
 */
@Composable
private fun FondoMapaDeSenderos(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        drawRect(brush = Brush.verticalGradient(listOf(VerdeBosque.copy(alpha = 0.25f), Color(0xFFF2F7F0))))
        val sendero = Path().apply {
            moveTo(size.width * 0.1f, size.height * 0.95f)
            cubicTo(
                size.width * 0.3f, size.height * 0.7f,
                size.width * 0.15f, size.height * 0.5f,
                size.width * 0.5f, size.height * 0.4f,
            )
            cubicTo(
                size.width * 0.8f, size.height * 0.3f,
                size.width * 0.7f, size.height * 0.15f,
                size.width * 0.9f, size.height * 0.05f,
            )
        }
        drawPath(sendero, color = VerdeNegro.copy(alpha = 0.15f), style = Stroke(width = 24f))
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(NaranjaAtardecer.copy(alpha = 0.3f), Color.Transparent),
                center = Offset(size.width * 0.85f, size.height * 0.1f),
                radius = size.width * 0.35f,
            ),
            radius = size.width * 0.35f,
            center = Offset(size.width * 0.85f, size.height * 0.1f),
        )
    }
}

/**
 * Estados disponible/iniciado/completado (sección 5.1 y 5.9 del maestro), diferenciados con
 * forma e icono, nunca solo con color: un anillo de progreso alrededor del icono y una marca
 * de verificación aparte cuando el sendero está completo.
 */
@Composable
private fun MarcadorDeSendero(senderoConProgreso: SenderoConProgreso, onClick: () -> Unit) {
    val completo = senderoConProgreso.especiesRegistradas >= senderoConProgreso.totalEspecies && senderoConProgreso.totalEspecies > 0
    val iniciado = senderoConProgreso.especiesRegistradas > 0
    val descripcionEstado = if (completo) stringResource(R.string.home_sendero_completado_cd) else ""
    val descripcion = "${senderoConProgreso.sendero.nombre}, " +
        stringResource(R.string.home_progreso, senderoConProgreso.especiesRegistradas, senderoConProgreso.totalEspecies) +
        descripcionEstado
    Column(
        modifier = Modifier
            .width(220.dp)
            .clickable(onClick = onClick)
            .semantics { contentDescription = descripcion },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box {
            // El icono ya trae su propio fondo circular (parte del arte); el estado "iniciado"
            // se marca con un anillo alrededor, no con un relleno detrás que quedaría oculto.
            IconoSendero(
                senderoId = senderoConProgreso.sendero.id,
                modifier = Modifier
                    .size(220.dp)
                    .then(
                        if (iniciado) {
                            Modifier.border(4.dp, MaterialTheme.colorScheme.tertiary, CircleShape)
                        } else {
                            Modifier
                        },
                    ),
            )
            if (completo) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(28.dp)
                        .shadow(2.dp, CircleShape)
                        .background(MaterialTheme.colorScheme.surface, CircleShape),
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = "${senderoConProgreso.especiesRegistradas}/${senderoConProgreso.totalEspecies}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}
