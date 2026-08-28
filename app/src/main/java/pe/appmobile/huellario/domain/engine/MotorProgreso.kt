package pe.appmobile.huellario.domain.engine

import pe.appmobile.huellario.domain.model.RegistroHuellario
import java.util.concurrent.TimeUnit

object MotorProgreso {
    fun calcularNuevasInsignias(
        historial: List<RegistroHuellario>,
        insigniasYaGanadas: Set<String>,
    ): Set<String> {
        val nuevas = mutableSetOf<String>()

        if (historial.isNotEmpty() && "primer_rastro" !in insigniasYaGanadas) {
            nuevas += "primer_rastro"
        }

        val senderosDistintos = historial.map { it.senderoId }.toSet()
        if (senderosDistintos.size >= 8 && "sendero_completo" !in insigniasYaGanadas) {
            nuevas += "sendero_completo"
        }

        return nuevas
    }

    fun calcularRacha(historial: List<RegistroHuellario>, hoy: Long): Int {
        if (historial.isEmpty()) return 0
        val diasConActividad = historial.map { TimeUnit.MILLISECONDS.toDays(it.fecha) }.toSortedSet()
        var racha = 0
        var diaActual = TimeUnit.MILLISECONDS.toDays(hoy)
        while (diaActual in diasConActividad) {
            racha++
            diaActual--
        }
        return racha
    }
}
