package pe.appmobile.huellario.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pe.appmobile.huellario.data.repository.HuellarioRepository
import pe.appmobile.huellario.data.repository.OpcionesDeRasgos
import pe.appmobile.huellario.domain.engine.MotorObservacion
import pe.appmobile.huellario.domain.model.DescripcionNino
import pe.appmobile.huellario.domain.model.Especie
import pe.appmobile.huellario.domain.model.Rasgo
import pe.appmobile.huellario.domain.model.Tamano

sealed class ResultadoIdentificacion {
    data class Acierto(val especie: Especie) : ResultadoIdentificacion()
    data class Fallo(val rasgo: Rasgo?) : ResultadoIdentificacion()
}

data class SenderoUiState(
    val nombreSendero: String = "",
    val especieObjetivo: Especie? = null,
    val descripcion: DescripcionNino = DescripcionNino(),
    val opciones: OpcionesDeRasgos = OpcionesDeRasgos(emptyList(), emptyList(), emptyList()),
    val candidatos: List<Especie> = emptyList(),
    val resultado: ResultadoIdentificacion? = null,
    val fallosConsecutivos: Int = 0,
    val senderoCompleto: Boolean = false,
    val cargando: Boolean = true,
)

class SenderoViewModel(
    private val repository: HuellarioRepository,
    private val senderoId: String,
) : ViewModel() {
    private val _uiState = MutableStateFlow(SenderoUiState())
    val uiState: StateFlow<SenderoUiState> = _uiState.asStateFlow()

    private var especiesDelSendero: List<Especie> = emptyList()

    init {
        viewModelScope.launch {
            especiesDelSendero = repository.obtenerEspeciesDeSendero(senderoId)
            val opciones = repository.obtenerOpcionesDeRasgos(senderoId)
            _uiState.value = _uiState.value.copy(opciones = opciones, cargando = false)
            cargarSiguienteObjetivo()
        }
    }

    private suspend fun cargarSiguienteObjetivo() {
        val registradas = repository.obtenerIdsEspeciesRegistradasDeSendero(senderoId)
        val siguiente = especiesDelSendero.firstOrNull { it.id !in registradas }
        _uiState.value = _uiState.value.copy(
            especieObjetivo = siguiente,
            descripcion = DescripcionNino(),
            candidatos = emptyList(),
            resultado = null,
            fallosConsecutivos = 0,
            senderoCompleto = siguiente == null,
        )
    }

    fun elegirTamano(tamano: Tamano?) = actualizarDescripcion(_uiState.value.descripcion.copy(tamano = tamano))
    fun elegirColor(color: String?) = actualizarDescripcion(_uiState.value.descripcion.copy(colorDominante = color))
    fun elegirDonde(donde: String?) = actualizarDescripcion(_uiState.value.descripcion.copy(donde = donde))
    fun elegirConducta(conducta: String?) = actualizarDescripcion(_uiState.value.descripcion.copy(conducta = conducta))

    private fun actualizarDescripcion(nuevaDescripcion: DescripcionNino) {
        val objetivo = _uiState.value.especieObjetivo ?: return
        viewModelScope.launch {
            val candidatos = repository.reducirCandidatos(objetivo, senderoId, nuevaDescripcion)
            _uiState.value = _uiState.value.copy(descripcion = nuevaDescripcion, candidatos = candidatos, resultado = null)
        }
    }

    fun elegirCandidato(especie: Especie) {
        val objetivo = _uiState.value.especieObjetivo ?: return
        val descripcionActual = _uiState.value.descripcion
        viewModelScope.launch {
            if (especie.id == objetivo.id) {
                repository.confirmarRegistro(especie.id, senderoId, descripcionActual, _uiState.value.candidatos.size)
                _uiState.value = _uiState.value.copy(
                    resultado = ResultadoIdentificacion.Acierto(objetivo),
                    fallosConsecutivos = 0,
                )
            } else {
                repository.registrarIntentoFallido(objetivo.id)
                val rasgo = MotorObservacion.primerRasgoNoCoincidente(descripcionActual, objetivo)
                val nuevosFallos = _uiState.value.fallosConsecutivos + 1
                _uiState.value = _uiState.value.copy(
                    resultado = ResultadoIdentificacion.Fallo(rasgo),
                    fallosConsecutivos = nuevosFallos,
                )
            }
        }
    }

    /** El niño cierra la explicación del fallo y vuelve a ajustar su descripción -- sin castigo. */
    fun cerrarFallo() {
        _uiState.value = _uiState.value.copy(resultado = null)
    }

    /** El niño ya vio la revelación y sigue con la siguiente especie del sendero. */
    fun continuarSiguienteEspecie() {
        viewModelScope.launch { cargarSiguienteObjetivo() }
    }

    class Factory(
        private val repository: HuellarioRepository,
        private val senderoId: String,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            SenderoViewModel(repository, senderoId) as T
    }
}
