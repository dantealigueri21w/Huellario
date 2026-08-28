package pe.appmobile.huellario.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import pe.appmobile.huellario.R
import pe.appmobile.huellario.domain.model.Especie
import pe.appmobile.huellario.domain.model.Rasgo
import pe.appmobile.huellario.domain.model.Tamano
import pe.appmobile.huellario.ui.art.IlustracionRastro
import pe.appmobile.huellario.ui.art.IlustracionRevelacion
import pe.appmobile.huellario.ui.components.PoseWayra
import pe.appmobile.huellario.ui.components.SelectorChips
import pe.appmobile.huellario.ui.components.WayraGuia
import pe.appmobile.huellario.ui.viewmodel.ResultadoIdentificacion
import pe.appmobile.huellario.ui.viewmodel.SenderoUiState

@Composable
fun SenderoScreen(
    uiState: SenderoUiState,
    onElegirTamano: (Tamano?) -> Unit,
    onElegirColor: (String?) -> Unit,
    onElegirDonde: (String?) -> Unit,
    onElegirConducta: (String?) -> Unit,
    onElegirCandidato: (Especie) -> Unit,
    onCerrarFallo: () -> Unit,
    onContinuar: () -> Unit,
) {
    if (uiState.cargando) return

    if (uiState.senderoCompleto) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            WayraGuia(pose = PoseWayra.SENTADO_ACTIVO, contentDescriptionBase = "Wayra")
            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.sendero_sendero_completo), style = MaterialTheme.typography.headlineLarge)
        }
        return
    }
    val especieObjetivo = uiState.especieObjetivo ?: return

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        val descripcionRastro = stringResource(R.string.sendero_cd_rastro)
        Row(verticalAlignment = Alignment.CenterVertically) {
            IlustracionRastro(
                tamano = especieObjetivo.tamano,
                modifier = Modifier.semantics { contentDescription = descripcionRastro },
            )
            Spacer(Modifier.width(8.dp))
            WayraGuia(
                pose = PoseWayra.SENTADO_QUIETO,
                contentDescriptionBase = stringResource(R.string.sendero_cd_ayuda),
                textoAyuda = stringResource(R.string.sendero_ayuda_generica),
            )
        }
        if (uiState.fallosConsecutivos >= 2 && uiState.resultado == null) {
            Text(
                text = stringResource(R.string.sendero_ayuda_con_pista),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
        Spacer(Modifier.height(16.dp))

        val etiquetaTamano = stringResource(R.string.sendero_pregunta_tamano)
        val textoChico = stringResource(R.string.sendero_tamano_pequeno)
        val textoMediano = stringResource(R.string.sendero_tamano_mediano)
        val textoGrande = stringResource(R.string.sendero_tamano_grande)
        SelectorChips(
            etiqueta = etiquetaTamano,
            opciones = listOf(textoChico, textoMediano, textoGrande),
            seleccionado = when (uiState.descripcion.tamano) {
                Tamano.PEQUENO -> textoChico
                Tamano.MEDIANO -> textoMediano
                Tamano.GRANDE -> textoGrande
                null -> null
            },
            onSeleccionar = { opcion ->
                onElegirTamano(
                    when (opcion) {
                        textoChico -> Tamano.PEQUENO
                        textoMediano -> Tamano.MEDIANO
                        textoGrande -> Tamano.GRANDE
                        else -> null
                    },
                )
            },
        )
        Spacer(Modifier.height(16.dp))

        SelectorChips(
            etiqueta = stringResource(R.string.sendero_pregunta_color),
            opciones = uiState.opciones.colores,
            seleccionado = uiState.descripcion.colorDominante,
            onSeleccionar = onElegirColor,
        )
        Spacer(Modifier.height(16.dp))

        SelectorChips(
            etiqueta = stringResource(R.string.sendero_pregunta_donde),
            opciones = uiState.opciones.dondes,
            seleccionado = uiState.descripcion.donde,
            onSeleccionar = onElegirDonde,
        )
        Spacer(Modifier.height(16.dp))

        SelectorChips(
            etiqueta = stringResource(R.string.sendero_pregunta_conducta),
            opciones = uiState.opciones.conductas,
            seleccionado = uiState.descripcion.conducta,
            onSeleccionar = onElegirConducta,
        )
        Spacer(Modifier.height(24.dp))

        if (uiState.candidatos.isNotEmpty() && uiState.resultado == null) {
            Text(stringResource(R.string.sendero_candidatos_titulo), style = MaterialTheme.typography.titleLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                uiState.candidatos.forEach { candidato ->
                    val descripcionCd = stringResource(R.string.sendero_cd_candidato, candidato.nombreComun)
                    Column(
                        modifier = Modifier
                            .heightIn(min = 120.dp)
                            .widthIn(min = 120.dp)
                            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
                            .clickable { onElegirCandidato(candidato) }
                            .padding(12.dp)
                            .semantics { contentDescription = descripcionCd },
                    ) {
                        Text(candidato.nombreComun, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }

        when (val resultado = uiState.resultado) {
            is ResultadoIdentificacion.Acierto -> PanelAcierto(resultado.especie, onContinuar)
            is ResultadoIdentificacion.Fallo -> PanelFallo(resultado.rasgo, onCerrarFallo)
            null -> {}
        }
    }
}

@Composable
private fun PanelAcierto(especie: Especie, onContinuar: () -> Unit) {
    val haptica = LocalHapticFeedback.current
    val escala = remember { Animatable(0.7f) }
    LaunchedEffect(especie.id) {
        haptica.performHapticFeedback(HapticFeedbackType.LongPress)
        escala.animateTo(1f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy))
    }
    val descripcionIlustracion = stringResource(R.string.revelacion_cd_ilustracion, especie.nombreComun)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp)
            .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.12f), RoundedCornerShape(20.dp))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        IlustracionRevelacion(
            grupo = especie.grupo,
            modifier = Modifier.size(180.dp).scale(escala.value).semantics { contentDescription = descripcionIlustracion },
        )
        Text(
            text = stringResource(R.string.revelacion_titulo, especie.nombreComun),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        if (especie.nombreCientifico.isNotBlank()) {
            Text(
                text = especie.nombreCientifico,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f),
            )
        }
        Text(
            text = stringResource(R.string.revelacion_dato, especie.donde, especie.conducta),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = stringResource(R.string.sendero_resultado_acierto),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.tertiary,
        )
        Spacer(Modifier.height(8.dp))
        Button(onClick = onContinuar) { Text(stringResource(R.string.sendero_continuar)) }
    }
}

@Composable
private fun PanelFallo(rasgo: Rasgo?, onCerrarFallo: () -> Unit) {
    val mensaje = when (rasgo) {
        Rasgo.TAMANO -> stringResource(R.string.sendero_fallo_rasgo_tamano)
        Rasgo.COLOR -> stringResource(R.string.sendero_fallo_rasgo_color)
        Rasgo.DONDE -> stringResource(R.string.sendero_fallo_rasgo_donde)
        Rasgo.CONDUCTA -> stringResource(R.string.sendero_fallo_rasgo_conducta)
        null -> stringResource(R.string.sendero_fallo_generico)
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp)
            .background(MaterialTheme.colorScheme.error.copy(alpha = 0.12f), RoundedCornerShape(20.dp))
            .padding(16.dp),
    ) {
        Text(stringResource(R.string.sendero_resultado_fallo_titulo), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.error)
        Text(mensaje, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(8.dp))
        Button(onClick = onCerrarFallo) { Text(stringResource(R.string.sendero_reintentar)) }
    }
}
