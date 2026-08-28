package pe.appmobile.huellario.domain.engine

import pe.appmobile.huellario.domain.model.Epoca
import pe.appmobile.huellario.domain.model.Especie

object MotorEpocaSimulada {
    fun especiesDisponibles(todas: List<Especie>, epocaActual: Epoca): List<String> =
        todas.filter { epocaActual in it.epocasDisponibles }.map { it.id }
}
