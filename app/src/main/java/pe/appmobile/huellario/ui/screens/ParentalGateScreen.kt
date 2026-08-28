package pe.appmobile.huellario.ui.screens

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import pe.appmobile.huellario.R
import pe.appmobile.huellario.data.repository.HuellarioRepository

@Composable
fun ParentalGateScreen(repository: HuellarioRepository, onVolver: () -> Unit) {
    var desbloqueado by remember { mutableStateOf(false) }
    var progresoMs by remember { mutableStateOf(0L) }
    var presionando by remember { mutableStateOf(false) }

    LaunchedEffect(presionando) {
        while (presionando && progresoMs < 3000L) {
            delay(50)
            progresoMs += 50
        }
        if (progresoMs >= 3000L) desbloqueado = true
        if (!presionando) progresoMs = 0L
    }

    if (!desbloqueado) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            presionando = true
                            tryAwaitRelease()
                            presionando = false
                        },
                    )
                },
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(stringResource(R.string.gate_instruccion))
                LinearProgressIndicator(progress = { (progresoMs / 3000f).coerceIn(0f, 1f) })
            }
        }
    } else {
        var especiesRegistradas by remember { mutableStateOf(0) }
        LaunchedEffect(Unit) {
            especiesRegistradas = repository.obtenerEstadisticas().totalEspeciesDistintas
        }
        val cdVolver = stringResource(R.string.gate_cd_volver)
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            IconButton(onClick = onVolver, modifier = Modifier.semantics { contentDescription = cdVolver }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
            }
            Text(stringResource(R.string.gate_titulo), style = MaterialTheme.typography.headlineLarge)
            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                Text(
                    "${stringResource(R.string.gate_progreso_titulo)}: $especiesRegistradas / 40",
                    modifier = Modifier.padding(16.dp),
                )
            }
            AjustesSonidoYVibracion()
        }
    }
}

@Composable
private fun AjustesSonidoYVibracion() {
    var sonido by remember { mutableStateOf(true) }
    var vibracion by remember { mutableStateOf(true) }
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(stringResource(R.string.gate_ajustes_sonido))
            Switch(checked = sonido, onCheckedChange = { sonido = it })
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(stringResource(R.string.gate_ajustes_vibracion))
            Switch(checked = vibracion, onCheckedChange = { vibracion = it })
        }
    }
}
