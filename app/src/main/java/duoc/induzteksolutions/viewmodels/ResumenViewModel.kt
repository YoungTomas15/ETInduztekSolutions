package duoc.induzteksolutions.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import duoc.induzteksolutions.dispositivo.NotificadorSincronizacion
import duoc.induzteksolutions.navegations.Rutas
import duoc.induzteksolutions.repository.ClimaRepository
import duoc.induzteksolutions.repository.ResultadoOperacion
import duoc.induzteksolutions.repository.VisitaRepository
import duoc.induzteksolutions.repository.models.Instalacion
import duoc.induzteksolutions.repository.models.ResumenVisita
import duoc.induzteksolutions.repository.models.puedeSincronizarse
import duoc.induzteksolutions.repository.network.ClimaRespuesta
import duoc.induzteksolutions.repository.network.ResultadoApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

sealed interface ResumenEstado {
    data object Cargando : ResumenEstado
    data class Listo(val resumen: ResumenVisita) : ResumenEstado
    data object NoEncontrada : ResumenEstado
}

class ResumenViewModel(
    estadoGuardado: SavedStateHandle,
    private val visitaRepository: VisitaRepository,
    private val climaRepository: ClimaRepository,
    private val notificador: NotificadorSincronizacion
) : ViewModel() {

    private val visitaId: Long = checkNotNull(estadoGuardado[Rutas.ARG_VISITA_ID])

    private val _clima = MutableStateFlow<EstadoRemoto<ClimaRespuesta>>(EstadoRemoto.Cargando)
    val clima: StateFlow<EstadoRemoto<ClimaRespuesta>> = _clima.asStateFlow()
    private var instalacionDelClima: Long? = null

    private val _sincronizando = MutableStateFlow(false)
    val sincronizando: StateFlow<Boolean> = _sincronizando.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    private val _visitaEliminada = MutableStateFlow(false)
    val visitaEliminada: StateFlow<Boolean> = _visitaEliminada.asStateFlow()

    val estado: StateFlow<ResumenEstado> = estadoDesde(
        visitaRepository.observarResumen(visitaId)
            .onEach { resumen -> resumen?.let { consultarClimaSiCambioLaInstalacion(it.instalacion) } }
            .map { resumen -> if (resumen == null) ResumenEstado.NoEncontrada else ResumenEstado.Listo(resumen) },
        valorInicial = ResumenEstado.Cargando
    )

    private val resumenActual: ResumenVisita? get() = (estado.value as? ResumenEstado.Listo)?.resumen

    // El clima es un dato de apoyo: si falla, el protocolo se sigue usando igual.
    private fun consultarClimaSiCambioLaInstalacion(instalacion: Instalacion) {
        if (instalacionDelClima == instalacion.id) return
        instalacionDelClima = instalacion.id
        viewModelScope.launch {
            _clima.value = EstadoRemoto.Cargando
            _clima.value = climaRepository.obtenerClimaActual(instalacion).comoEstadoRemoto()
        }
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }

    fun finalizarVisita() {
        val resumen = resumenActual ?: return
        if (resumen.equipos.isEmpty()) {
            _mensaje.value = "Agrega al menos un equipo antes de finalizar"
            return
        }
        viewModelScope.launch {
            visitaRepository.finalizarVisita(resumen.visita.id)
            _mensaje.value = "Visita finalizada: el protocolo quedó listo"
        }
    }

    fun sincronizarVisita() {
        val resumen = resumenActual ?: return
        if (!resumen.visita.puedeSincronizarse || _sincronizando.value) return
        viewModelScope.launch {
            _sincronizando.value = true
            when (val resultado = visitaRepository.sincronizar(resumen)) {
                is ResultadoApi.Exito -> {
                    _mensaje.value = "Protocolo enviado al servidor (registro N° ${resultado.datos.id})"
                    notificador.avisarProtocoloEnviado(resumen.visita.id, resultado.datos.id)
                }
                is ResultadoApi.ErrorServidor, ResultadoApi.SinConexion -> {
                    _mensaje.value = "No se pudo sincronizar: ${resultado.mensaje}. Queda guardado en el teléfono."
                    notificador.avisarEnvioFallido(resumen.visita.id, resultado.mensaje)
                }
            }
            _sincronizando.value = false
        }
    }

    fun eliminarRevision(revisionId: Long) {
        viewModelScope.launch {
            visitaRepository.eliminarRevision(revisionId)
            _mensaje.value = "Equipo quitado de la visita"
        }
    }

    fun eliminarVisita() {
        val visita = resumenActual?.visita ?: return
        viewModelScope.launch {
            when (val resultado = visitaRepository.eliminarVisita(visita)) {
                is ResultadoOperacion.Exito -> _visitaEliminada.value = true
                is ResultadoOperacion.Error -> _mensaje.value = resultado.mensaje
            }
        }
    }
}
