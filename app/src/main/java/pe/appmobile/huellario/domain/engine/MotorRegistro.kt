package pe.appmobile.huellario.domain.engine

import pe.appmobile.huellario.domain.model.RegistroHuellario

object MotorRegistro {
    fun crearRegistro(especieId: String, senderoId: String, fecha: Long): RegistroHuellario =
        RegistroHuellario(especieId = especieId, senderoId = senderoId, fecha = fecha, confirmado = true)

    fun esRegistroValido(registro: RegistroHuellario): Boolean =
        registro.especieId.isNotBlank() && registro.senderoId.isNotBlank() && registro.fecha > 0
}
