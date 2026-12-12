package duoc.induzteksolutions.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import duoc.induzteksolutions.navegations.Rutas
import duoc.induzteksolutions.repository.ClienteRepository
import duoc.induzteksolutions.repository.ResultadoOperacion
import duoc.induzteksolutions.repository.TecnicoRepository
import duoc.induzteksolutions.repository.VisitaRepository
import duoc.induzteksolutions.repository.models.Cliente
import duoc.induzteksolutions.repository.models.ID_NUEVO
import duoc.induzteksolutions.repository.models.Instalacion
import duoc.induzteksolutions.repository.models.Visita
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class VisitaErrores(
    val cliente: String? = null,
    val instalacion: String? = null
) {
    fun hayErrores(): Boolean = cliente != null || instalacion != null
}

data class VisitaFormEstado(
    val visitaEditada: Visita? = null,
    val tecnico: String = "",
    val fechaHora: Long = System.currentTimeMillis(),
    val clienteId: Long? = null,
    val instalacionId: Long? = null,
    val observaciones: String = "",
    val instalaciones: List<Instalacion> = emptyList(),
    val lugarBloqueado: Boolean = false,
    val cargando: Boolean = true,
    val errores: VisitaErrores = VisitaErrores(),
    val guardando: Boolean = false,
    val intentosFallidos: Int = 0,
    val visitaGuardadaId: Long? = null,
    val mensajeError: String? = null
) {
    val esEdicion: Boolean get() = visitaEditada != null
}

class VisitaFormViewModel(
    estadoGuardado: SavedStateHandle,
    private val visitaRepository: VisitaRepository,
    private val clienteRepository: ClienteRepository,
    tecnicoRepository: TecnicoRepository
) : ViewModel() {

    private val visitaId: Long = estadoGuardado[Rutas.ARG_VISITA_ID] ?: ID_NUEVO

    val clientes: StateFlow<List<Cliente>> = estadoDesde(clienteRepository.clientes, valorInicial = emptyList())

    private val _estado = MutableStateFlow(
        VisitaFormEstado(tecnico = tecnicoRepository.sesion.value?.tecnico?.nombre.orEmpty())
    )
    val estado: StateFlow<VisitaFormEstado> = _estado.asStateFlow()

    init {
        if (visitaId == ID_NUEVO) _estado.update { it.copy(cargando = false) }
        else cargarVisitaExistente()
    }

    private fun cargarVisitaExistente() = viewModelScope.launch {
        val visita = visitaRepository.obtenerVisita(visitaId)
        if (visita == null) {
            _estado.update { it.copy(cargando = false, mensajeError = "No se encontró la visita N° $visitaId") }
            return@launch
        }
        val instalacion = clienteRepository.obtenerInstalacion(visita.instalacionId)
        val instalacionesDelCliente = instalacion?.let { clienteRepository.obtenerInstalacionesDe(it.clienteId) }.orEmpty()
        // Si ya hay equipos revisados, cambiar la instalación dejaría equipos de otro lugar en el protocolo.
        val lugarBloqueado = visita.finalizada || visitaRepository.tieneEquiposRevisados(visitaId)
        _estado.update {
            it.copy(
                visitaEditada = visita,
                tecnico = visita.tecnico,
                fechaHora = visita.fechaHora,
                clienteId = instalacion?.clienteId,
                instalacionId = visita.instalacionId,
                observaciones = visita.observaciones,
                instalaciones = instalacionesDelCliente,
                lugarBloqueado = lugarBloqueado,
                cargando = false
            )
        }
    }

    fun onClienteCambia(clienteId: Long) {
        _estado.update {
            it.copy(
                clienteId = clienteId,
                instalacionId = null,
                instalaciones = emptyList(),
                errores = it.errores.copy(cliente = null, instalacion = null)
            )
        }
        viewModelScope.launch {
            val instalaciones = clienteRepository.obtenerInstalacionesDe(clienteId)
            _estado.update { it.copy(instalaciones = instalaciones) }
        }
    }

    fun onInstalacionCambia(instalacionId: Long) {
        _estado.update { it.copy(instalacionId = instalacionId, errores = it.errores.copy(instalacion = null)) }
    }

    fun onObservacionesCambia(observaciones: String) {
        _estado.update { it.copy(observaciones = observaciones.take(Validaciones.MAXIMO_TEXTO)) }
    }

    fun guardarVisita() {
        val formulario = _estado.value
        if (formulario.guardando) return

        val errores = VisitaErrores(
            cliente = Validaciones.validarSeleccion(formulario.clienteId, "el cliente"),
            instalacion = Validaciones.validarSeleccion(formulario.instalacionId, "la instalación")
        )
        if (errores.hayErrores()) {
            _estado.update { it.copy(errores = errores, intentosFallidos = it.intentosFallidos + 1) }
            return
        }
        val instalacionId = formulario.instalacionId ?: return

        viewModelScope.launch {
            _estado.update { it.copy(guardando = true, mensajeError = null) }
            when (val resultado = guardarEnBaseDeDatos(formulario, instalacionId)) {
                is ResultadoOperacion.Exito -> _estado.update { it.copy(guardando = false, visitaGuardadaId = resultado.valor) }
                is ResultadoOperacion.Error -> _estado.update { it.copy(guardando = false, mensajeError = resultado.mensaje) }
            }
        }
    }

    private suspend fun guardarEnBaseDeDatos(formulario: VisitaFormEstado, instalacionId: Long): ResultadoOperacion<Long> {
        val observaciones = formulario.observaciones.trim()
        val visitaEditada = formulario.visitaEditada
            ?: return visitaRepository.crearVisita(
                Visita(
                    instalacionId = instalacionId,
                    tecnico = formulario.tecnico,
                    fechaHora = formulario.fechaHora,
                    observaciones = observaciones
                )
            )
        return visitaRepository.actualizarVisita(
            visitaEditada.copy(instalacionId = instalacionId, observaciones = observaciones)
        )
    }
}
