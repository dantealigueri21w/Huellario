package pe.appmobile.huellario.domain.engine

import pe.appmobile.huellario.domain.model.DescripcionNino
import pe.appmobile.huellario.domain.model.Especie

object MotorObservacion {
    fun reducirCandidatos(
        especiesDelSendero: List<Especie>,
        especieReal: Especie,
        descripcion: DescripcionNino,
    ): List<Especie> {
        val delMismoSendero = especiesDelSendero.filter { it.senderoId == especieReal.senderoId }

        fun rasgosCoincidentes(especie: Especie): Int {
            var coincidencias = 0
            if (descripcion.tamano != null && descripcion.tamano == especie.tamano) coincidencias++
            if (descripcion.colorDominante != null &&
                descripcion.colorDominante.equals(especie.colorDominante, ignoreCase = true)
            ) coincidencias++
            if (descripcion.donde != null && descripcion.donde.equals(especie.donde, ignoreCase = true)) coincidencias++
            if (descripcion.conducta != null &&
                descripcion.conducta.equals(especie.conducta, ignoreCase = true)
            ) coincidencias++
            return coincidencias
        }

        val coincidenciasReal = rasgosCoincidentes(especieReal)
        val tamanoLista = when (coincidenciasReal) {
            4 -> 1
            3 -> 2
            2 -> 3
            else -> 4
        }.coerceAtMost(delMismoSendero.size)

        val ordenadas = delMismoSendero
            .sortedByDescending { rasgosCoincidentes(it) }
            .take(tamanoLista)

        return if (especieReal in ordenadas) {
            ordenadas
        } else {
            (ordenadas.dropLast(1) + especieReal)
        }
    }
}
