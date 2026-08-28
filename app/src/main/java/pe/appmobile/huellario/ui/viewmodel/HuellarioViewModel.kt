package pe.appmobile.huellario.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pe.appmobile.huellario.data.repository.EntradaHuellario
import pe.appmobile.huellario.data.repository.EstadisticasHuellario
import pe.appmobile.huellario.data.repository.HuellarioRepository

data class HuellarioUiState(
    val entradas: List<EntradaHuellario> = emptyList(),
    val estadisticas: EstadisticasHuellario = EstadisticasHuellario(null, null, 0),
    val cargando: Boolean = true,
)

class HuellarioViewModel(private val repository: HuellarioRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(HuellarioUiState())
    val uiState: StateFlow<HuellarioUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _uiState.value = HuellarioUiState(
                entradas = repository.obtenerHuellarioCompleto(),
                estadisticas = repository.obtenerEstadisticas(),
                cargando = false,
            )
        }
    }

    class Factory(private val repository: HuellarioRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = HuellarioViewModel(repository) as T
    }
}
