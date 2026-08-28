package pe.appmobile.huellario.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pe.appmobile.huellario.data.repository.HuellarioRepository
import pe.appmobile.huellario.data.repository.SenderoConProgreso

data class HomeUiState(
    val senderos: List<SenderoConProgreso> = emptyList(),
    val totalEspeciesRegistradas: Int = 0,
    val cargando: Boolean = true,
)

class HomeViewModel(private val repository: HuellarioRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.sembrarSiEsPrimerLanzamiento()
            cargar()
        }
    }

    fun recargar() {
        viewModelScope.launch { cargar() }
    }

    private suspend fun cargar() {
        _uiState.value = HomeUiState(
            senderos = repository.obtenerSenderosConProgreso(),
            totalEspeciesRegistradas = repository.obtenerEstadisticas().totalEspeciesDistintas,
            cargando = false,
        )
    }

    class Factory(private val repository: HuellarioRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = HomeViewModel(repository) as T
    }
}
