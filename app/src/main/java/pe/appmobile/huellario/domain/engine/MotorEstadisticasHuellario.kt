package pe.appmobile.huellario.domain.engine

import pe.appmobile.huellario.domain.model.RegistroHuellario

object MotorEstadisticasHuellario {
    fun especieMasRegistrada(registros: List<RegistroHuellario>): String? =
        registros.groupingBy { it.especieId }.eachCount().maxByOrNull { it.value }?.key

    fun senderoMasVisitado(registros: List<RegistroHuellario>): String? =
        registros.groupingBy { it.senderoId }.eachCount().maxByOrNull { it.value }?.key

    fun totalEspeciesDistintasRegistradas(registros: List<RegistroHuellario>): Int =
        registros.map { it.especieId }.toSet().size
}
