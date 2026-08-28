package pe.appmobile.huellario.data.repository

import pe.appmobile.huellario.data.AppDatabase
import pe.appmobile.huellario.data.entity.CaracteristicaObservadaEntity
import pe.appmobile.huellario.data.entity.EspecieEntity
import pe.appmobile.huellario.data.entity.RachaEntity
import pe.appmobile.huellario.data.entity.RegistroHuellarioEntity
import pe.appmobile.huellario.data.entity.RepasoPendienteEntity
import pe.appmobile.huellario.data.seed.SeedData
import pe.appmobile.huellario.domain.engine.MotorEstadisticasHuellario
import pe.appmobile.huellario.domain.engine.MotorObservacion
import pe.appmobile.huellario.domain.engine.MotorProgreso
import pe.appmobile.huellario.domain.engine.MotorRegistro
import pe.appmobile.huellario.domain.engine.MotorRepaso
import pe.appmobile.huellario.domain.model.DescripcionNino
import pe.appmobile.huellario.domain.model.Epoca
import pe.appmobile.huellario.domain.model.Especie
import pe.appmobile.huellario.domain.model.GrupoBiologico
import pe.appmobile.huellario.domain.model.RegistroHuellario
import pe.appmobile.huellario.domain.model.RepasoPendiente
import pe.appmobile.huellario.domain.model.Tamano

data class EstadisticasHuellario(
    val especieMasRegistrada: String?,
    val senderoMasVisitado: String?,
    val totalEspeciesDistintas: Int,
)

data class SenderoConProgreso(
    val sendero: pe.appmobile.huellario.data.entity.SenderoEntity,
    val especiesRegistradas: Int,
    val totalEspecies: Int,
)

data class OpcionesDeRasgos(val colores: List<String>, val dondes: List<String>, val conductas: List<String>)

data class EntradaHuellario(val especie: Especie, val nombreSendero: String, val fecha: Long)

class HuellarioRepository(private val db: AppDatabase) {

    suspend fun sembrarSiEsPrimerLanzamiento() {
        if (db.senderoDao().obtenerTodos().isNotEmpty()) return
        db.senderoDao().insertarTodos(SeedData.senderos)
        db.especieDao().insertarTodas(SeedData.especies)
        db.insigniaDao().insertarTodas(SeedData.insignias)
    }

    suspend fun obtenerEspeciesDeSendero(senderoId: String): List<Especie> =
        db.especieDao().obtenerPorSendero(senderoId).map { it.toDomain() }

    suspend fun reducirCandidatos(especieReal: Especie, senderoId: String, descripcion: DescripcionNino): List<Especie> {
        val especiesDelSendero = obtenerEspeciesDeSendero(senderoId)
        return MotorObservacion.reducirCandidatos(especiesDelSendero, especieReal, descripcion)
    }

    suspend fun confirmarRegistro(
        especieId: String,
        senderoId: String,
        descripcion: DescripcionNino,
        candidatosMostrados: Int,
    ): Boolean {
        val ahora = System.currentTimeMillis()
        val registro = MotorRegistro.crearRegistro(especieId, senderoId, ahora)
        if (!MotorRegistro.esRegistroValido(registro) || db.especieDao().obtenerPorId(especieId) == null) {
            return false
        }

        val registroId = db.registroHuellarioDao().insertar(
            RegistroHuellarioEntity(especieId = especieId, senderoId = senderoId, fecha = ahora, confirmado = true),
        )
        db.caracteristicaObservadaDao().insertar(
            CaracteristicaObservadaEntity(
                registroId = registroId,
                tamanoObservado = descripcion.tamano?.name,
                colorObservado = descripcion.colorDominante,
                dondeObservado = descripcion.donde,
                conductaObservada = descripcion.conducta,
                candidatosMostrados = candidatosMostrados,
            ),
        )
        actualizarProgreso()
        return true
    }

    suspend fun obtenerEstadisticas(): EstadisticasHuellario {
        val historial = obtenerHistorialDominio()
        val especieId = MotorEstadisticasHuellario.especieMasRegistrada(historial)
        val senderoId = MotorEstadisticasHuellario.senderoMasVisitado(historial)
        return EstadisticasHuellario(
            especieMasRegistrada = especieId?.let { db.especieDao().obtenerPorId(it)?.nombreComun },
            senderoMasVisitado = senderoId?.let { id -> db.senderoDao().obtenerTodos().firstOrNull { it.id == id }?.nombre },
            totalEspeciesDistintas = MotorEstadisticasHuellario.totalEspeciesDistintasRegistradas(historial),
        )
    }

    private suspend fun obtenerHistorialDominio(): List<RegistroHuellario> =
        db.registroHuellarioDao().obtenerTodos().map {
            RegistroHuellario(especieId = it.especieId, senderoId = it.senderoId, fecha = it.fecha, confirmado = it.confirmado)
        }

    suspend fun registrarIntentoFallido(especieRealId: String) {
        val ahora = System.currentTimeMillis()
        val existente = db.repasoPendienteDao().obtenerPorId(especieRealId)
        val nuevoIntervalo = MotorRepaso.calcularProximoIntervalo(existente?.intervaloDias ?: 1, acerto = false)
        db.repasoPendienteDao().guardar(
            RepasoPendienteEntity(
                itemId = especieRealId,
                fechaUltimoFallo = ahora,
                intervaloDias = nuevoIntervalo,
                proximaRevision = MotorRepaso.calcularProximaRevision(ahora, nuevoIntervalo),
            ),
        )
    }

    suspend fun obtenerPendientesDeRepasoHoy(hoy: Long): List<RepasoPendiente> =
        db.repasoPendienteDao().obtenerPendientesParaHoy(hoy).map {
            RepasoPendiente(it.itemId, it.fechaUltimoFallo, it.intervaloDias, it.proximaRevision)
        }

    private suspend fun actualizarProgreso() {
        val historial = obtenerHistorialDominio()
        val yaGanadas = db.insigniaDao().obtenerIdsGanadas().toSet()
        val nuevas = MotorProgreso.calcularNuevasInsignias(historial, yaGanadas).toMutableSet()

        val totalDistintas = MotorEstadisticasHuellario.totalEspeciesDistintasRegistradas(historial)
        if (totalDistintas >= 20 && "huellario_lleno" !in yaGanadas) {
            nuevas += "huellario_lleno"
        }

        val ahora = System.currentTimeMillis()
        nuevas.forEach { db.insigniaDao().marcarObtenida(it, ahora) }

        val racha = MotorProgreso.calcularRacha(historial, hoy = ahora)
        db.rachaDao().guardar(RachaEntity(diasConsecutivos = racha, ultimaFechaActividad = ahora))
    }

    suspend fun obtenerSenderosConProgreso(): List<SenderoConProgreso> {
        val historial = obtenerHistorialDominio()
        return db.senderoDao().obtenerTodos().sortedBy { it.orden }.map { sendero ->
            val totalEspecies = db.especieDao().obtenerPorSendero(sendero.id).size
            val registradas = historial.filter { it.senderoId == sendero.id }.map { it.especieId }.toSet().size
            SenderoConProgreso(sendero, registradas, totalEspecies)
        }
    }

    suspend fun obtenerIdsEspeciesRegistradasDeSendero(senderoId: String): Set<String> =
        db.registroHuellarioDao().obtenerTodos().filter { it.senderoId == senderoId }.map { it.especieId }.toSet()

    /** El Huellario completo -- una ficha real por cada especie confirmada, la más reciente primero. */
    suspend fun obtenerHuellarioCompleto(): List<EntradaHuellario> {
        val registros = db.registroHuellarioDao().obtenerTodos().sortedByDescending { it.fecha }
        val senderosPorId = db.senderoDao().obtenerTodos().associateBy { it.id }
        return registros.mapNotNull { registro ->
            val especie = db.especieDao().obtenerPorId(registro.especieId)?.toDomain() ?: return@mapNotNull null
            val nombreSendero = senderosPorId[registro.senderoId]?.nombre ?: registro.senderoId
            EntradaHuellario(especie = especie, nombreSendero = nombreSendero, fecha = registro.fecha)
        }
    }

    suspend fun obtenerOpcionesDeRasgos(senderoId: String): OpcionesDeRasgos {
        val especies = obtenerEspeciesDeSendero(senderoId)
        return OpcionesDeRasgos(
            colores = especies.map { it.colorDominante }.distinct(),
            dondes = especies.map { it.donde }.distinct(),
            conductas = especies.map { it.conducta }.distinct(),
        )
    }
}

private fun EspecieEntity.toDomain(): Especie = Especie(
    id = id,
    nombreComun = nombreComun,
    nombreCientifico = nombreCientifico,
    senderoId = senderoId,
    tamano = Tamano.valueOf(tamano),
    colorDominante = colorDominante,
    donde = donde,
    conducta = conducta,
    grupo = GrupoBiologico.valueOf(grupo),
    epocasDisponibles = epocasDisponiblesCsv.split(",").map { Epoca.valueOf(it) }.toSet(),
)
