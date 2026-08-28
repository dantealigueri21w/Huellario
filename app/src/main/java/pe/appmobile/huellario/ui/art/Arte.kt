package pe.appmobile.huellario.ui.art

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import pe.appmobile.huellario.R
import pe.appmobile.huellario.domain.model.GrupoBiologico
import pe.appmobile.huellario.domain.model.Tamano

/**
 * El rastro que el niño describe: una sola pieza vectorial (`res/drawable/rastro_generico.xml`,
 * sección 4.1.5 del maestro) reutilizada por las 40 especies, escalando solo su tamaño en
 * pantalla según [tamano] -- nunca un dibujo específico de la especie objetivo, porque el punto
 * de la mecánica es describir antes de ver qué es.
 */
@Composable
fun IlustracionRastro(tamano: Tamano, modifier: Modifier = Modifier) {
    val ladoBase = 160.dp
    val escala = when (tamano) {
        Tamano.PEQUENO -> 0.7f
        Tamano.MEDIANO -> 0.85f
        Tamano.GRANDE -> 1f
    }
    Image(
        painter = painterResource(R.drawable.rastro_generico),
        contentDescription = null,
        modifier = modifier.size(ladoBase * escala),
    )
}

private val iconosPorSendero = mapOf(
    "bosque_niebla" to R.drawable.icono_bosque_niebla,
    "puna_alta" to R.drawable.icono_puna_alta,
    "valle_verde" to R.drawable.icono_valle_verde,
    "costa_rocosa" to R.drawable.icono_costa_rocosa,
    "humedal" to R.drawable.icono_humedal,
    "bosque_seco" to R.drawable.icono_bosque_seco,
    "quebrada" to R.drawable.icono_quebrada,
    "paramo_alto" to R.drawable.icono_paramo_alto,
)

/** Icono del sendero en el mapa (objetivo táctil de 120dp, sección 6): sube el detalle. */
@Composable
fun IconoSendero(senderoId: String, modifier: Modifier = Modifier) {
    val recurso = iconosPorSendero[senderoId] ?: R.drawable.rastro_generico
    Image(painter = painterResource(recurso), contentDescription = null, modifier = modifier)
}

private val insigniasPorId = mapOf(
    "primer_rastro" to R.drawable.insignia_primer_rastro,
    "buen_ojo" to R.drawable.insignia_buen_ojo,
    "explorador_de_niebla" to R.drawable.insignia_explorador_de_niebla,
    "guardian_de_puna" to R.drawable.insignia_guardian_de_puna,
    "ave_rara" to R.drawable.insignia_ave_rara,
    "huellario_lleno" to R.drawable.insignia_huellario_lleno,
    "sendero_completo" to R.drawable.insignia_sendero_completo,
    "estacion_fiel" to R.drawable.insignia_estacion_fiel,
    "ojo_entrenado" to R.drawable.insignia_ojo_entrenado,
    "cuaderno_vivo" to R.drawable.insignia_cuaderno_vivo,
    "racha_del_explorador" to R.drawable.insignia_racha_del_explorador,
)

/**
 * Una de las 11 insignias. [conseguida] en `false` la muestra atenuada con una matriz de
 * saturación -- nunca `ColorFilter.tint(..., BlendMode.Color)`, que pinta también los píxeles
 * transparentes y deja un cuadro visible detrás de la medalla redonda (sección 4.1.5).
 */
@Composable
fun Insignia(id: String, conseguida: Boolean, modifier: Modifier = Modifier) {
    val recurso = insigniasPorId[id] ?: return
    Image(
        painter = painterResource(recurso),
        contentDescription = null,
        colorFilter = if (conseguida) null else ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }),
        modifier = modifier
            .shadow(if (conseguida) 6.dp else 0.dp, shape = CircleShape)
            .size(64.dp),
    )
}

private val revelacionPorGrupo = mapOf(
    GrupoBiologico.AVE to R.drawable.revelacion_ave,
    GrupoBiologico.MAMIFERO to R.drawable.revelacion_mamifero,
    GrupoBiologico.ANFIBIO_REPTIL to R.drawable.revelacion_anfibio_reptil,
    GrupoBiologico.PLANTA to R.drawable.revelacion_planta,
    GrupoBiologico.INSECTO_POLINIZADOR to R.drawable.revelacion_insecto_polinizador,
)

/**
 * El premio al confirmar la especie correcta: una silueta propia de su grupo biológico, con
 * volumen y sombra de contacto -- nunca la misma [IlustracionRastro] genérica otra vez, porque
 * acertar tiene que sentirse distinto de fallar (sección 2.1 del handoff de esta app).
 */
@Composable
fun IlustracionRevelacion(grupo: GrupoBiologico, modifier: Modifier = Modifier) {
    val recurso = revelacionPorGrupo[grupo] ?: R.drawable.revelacion_ave
    Image(painter = painterResource(recurso), contentDescription = null, modifier = modifier.size(180.dp))
}
