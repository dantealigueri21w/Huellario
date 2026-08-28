package pe.appmobile.huellario.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * Fila de opciones tocables para describir un rasgo real (tamaño, color, dónde, conducta).
 * [seleccionado] puede ser null: el niño no está obligado a describir los 4 rasgos para que la
 * lista de candidatos se reduzca (ver MotorObservacion) -- describir menos solo deja una lista
 * más larga, nunca bloquea el avance.
 *
 * El estado elegido/no elegido nunca depende solo del color (sección 6 del maestro): el chip
 * elegido suma un borde más grueso de otro color y una marca de verificación explícita.
 */
@Composable
fun SelectorChips(
    etiqueta: String,
    opciones: List<String>,
    seleccionado: String?,
    onSeleccionar: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(etiqueta, style = MaterialTheme.typography.titleLarge)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            opciones.forEach { opcion ->
                val estaElegida = opcion == seleccionado
                Box(
                    modifier = Modifier
                        .heightIn(min = 120.dp)
                        .widthIn(min = 120.dp)
                        .background(
                            color = if (estaElegida) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp),
                        )
                        .border(
                            width = if (estaElegida) 4.dp else 1.dp,
                            color = if (estaElegida) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(16.dp),
                        )
                        .clickable { onSeleccionar(if (estaElegida) null else opcion) }
                        .padding(12.dp)
                        .semantics {
                            contentDescription = opcion
                            selected = estaElegida
                        },
                ) {
                    Text(
                        text = opcion,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (estaElegida) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.align(Alignment.CenterStart),
                    )
                    if (estaElegida) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.onTertiary),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.padding(3.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
