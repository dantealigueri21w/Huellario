package pe.appmobile.huellario.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import pe.appmobile.huellario.R
import pe.appmobile.huellario.data.repository.EntradaHuellario
import pe.appmobile.huellario.ui.art.IlustracionRevelacion
import pe.appmobile.huellario.ui.components.PoseWayra
import pe.appmobile.huellario.ui.components.WayraGuia
import pe.appmobile.huellario.ui.viewmodel.HuellarioUiState

private val formatoFecha = DateTimeFormatter.ofPattern("d 'de' MMMM", Locale.Builder().setLanguage("es").setRegion("PE").build())

@Composable
fun HuellarioScreen(uiState: HuellarioUiState, onVolver: () -> Unit) {
    if (uiState.cargando) return

    val cdVolver = stringResource(R.string.huellario_cd_volver)
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        IconButton(onClick = onVolver, modifier = Modifier.semantics { contentDescription = cdVolver }) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
        }
        Text(stringResource(R.string.huellario_titulo), style = MaterialTheme.typography.headlineLarge)
        Text(
            stringResource(R.string.huellario_total, uiState.estadisticas.totalEspeciesDistintas),
            style = MaterialTheme.typography.bodyLarge,
        )
        uiState.estadisticas.especieMasRegistrada?.let {
            Text(stringResource(R.string.huellario_especie_mas_vista, it), style = MaterialTheme.typography.bodyMedium)
        }
        uiState.estadisticas.senderoMasVisitado?.let {
            Text(stringResource(R.string.huellario_sendero_mas_visitado, it), style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(Modifier.height(16.dp))

        if (uiState.entradas.isEmpty()) {
            Row {
                WayraGuia(pose = PoseWayra.OLFATEANDO, contentDescriptionBase = "Wayra")
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.huellario_vacio), style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                uiState.entradas.forEach { entrada -> FichaEspecie(entrada) }
            }
        }
    }
}

@Composable
private fun FichaEspecie(entrada: EntradaHuellario) {
    val fechaTexto = formatoFecha.format(Instant.ofEpochMilli(entrada.fecha).atZone(ZoneId.systemDefault()))
    val descripcion = stringResource(R.string.huellario_cd_ficha, entrada.especie.nombreComun, fechaTexto, entrada.nombreSendero)
    Column(
        modifier = Modifier
            .widthIn(min = 140.dp)
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
            .padding(12.dp)
            .semantics { contentDescription = descripcion },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        IlustracionRevelacion(grupo = entrada.especie.grupo, modifier = Modifier.size(72.dp))
        Text(entrada.especie.nombreComun, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
        Text(entrada.nombreSendero, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
        Text(fechaTexto, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
    }
}
