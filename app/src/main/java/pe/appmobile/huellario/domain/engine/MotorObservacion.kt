package pe.appmobile.huellario.domain.engine

import pe.appmobile.huellario.domain.model.DescripcionNino
import pe.appmobile.huellario.domain.model.Especie
import pe.appmobile.huellario.domain.model.Rasgo

object MotorObservacion {
    /**
     * El primer rasgo que el niño describió y que no coincide con la especie real, en el orden
     * tamaño-color-dónde-conducta. Devuelve null si no describió ningún rasgo o si todos los que
     * describió coinciden -- en ese caso el fallo no puede explicarse por un rasgo concreto.
     */
    fun primerRasgoNoCoincidente(descripcion: DescripcionNino, especieReal: Especie): Rasgo? {
        if (descripcion.tamano != null && descripcion.tamano != especieReal.tamano) return Rasgo.TAMANO
        if (descripcion.colorDominante != null &&
            !descripcion.colorDominante.equals(especieReal.colorDominante, ignoreCase = true)
        ) return Rasgo.COLOR
        if (descripcion.donde != null && !descripcion.donde.equals(especieReal.donde, ignoreCase = true)) return Rasgo.DONDE
        if (descripcion.conducta != null &&
            !descripcion.conducta.equals(especieReal.conducta, ignoreCase = true)
        ) return Rasgo.CONDUCTA
        return null
    }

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
