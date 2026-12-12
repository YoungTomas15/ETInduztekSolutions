package duoc.induzteksolutions.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import duoc.induzteksolutions.repository.VisitaRepository
import duoc.induzteksolutions.repository.network.VisitaRemota
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Lo que hay guardado en MySQL (GET /api/visitas). Es de solo lectura. */
class ProtocolosServidorViewModel(private val visitaRepository: VisitaRepository) : ViewModel() {

    private val _protocolos = MutableStateFlow<EstadoRemoto<List<VisitaRemota>>>(EstadoRemoto.Cargando)
    val protocolos: StateFlow<EstadoRemoto<List<VisitaRemota>>> = _protocolos.asStateFlow()

    init {
        cargarProtocolos()
    }

    fun cargarProtocolos() {
        viewModelScope.launch {
            _protocolos.value = EstadoRemoto.Cargando
            _protocolos.value = visitaRepository.obtenerVisitasDelServidor().comoEstadoRemoto()
        }
    }
}
