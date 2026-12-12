package duoc.induzteksolutions.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import duoc.induzteksolutions.navegations.Rutas
import duoc.induzteksolutions.repository.EquipoRepository
import duoc.induzteksolutions.repository.ResultadoOperacion
import duoc.induzteksolutions.repository.VisitaRepository
import duoc.induzteksolutions.repository.models.Equipo
import duoc.induzteksolutions.repository.models.EstadoEquipo
import duoc.induzteksolutions.repository.models.ID_NUEVO
import duoc.induzteksolutions.repository.models.Medicion
import duoc.induzteksolutions.repository.models.MedicionAnterior
import duoc.induzteksolutions.repository.models.Parametro
import duoc.induzteksolutions.repository.models.Revision
import duoc.induzteksolutions.repository.models.buscarEstado
import duoc.induzteksolutions.repository.models.buscarTipo
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CampoMedicion(
    val parametro: Parametro,
    val valor: String = "",
    val error: String? = null,
    val anterior: MedicionAnterior? = null
)

data class RevisionErrores(
    val equipo: String? = null,
    val estado: String? = null,
    val justificacion: String? = null
) {
    fun hayErrores(): Boolean = listOf(equipo, estado, justificacion).any { it != null }
}

data class RevisionFormEstado(
    val esEdicion: Boolean = false,
    val equiposDisponibles: List<Equipo> = emptyList(),
    val equipoId: Long? = null,
    val estado: EstadoEquipo? = null,
    val justificacion: String = "",
    val mediciones: List<CampoMedicion> = emptyList(),
    val fotoUri: String? = null,
    val cargando: Boolean = true,
    val errores: RevisionErrores = RevisionErrores(),
    val guardando: Boolean = false,
    val intentosFallidos: Int = 0,
    val guardada: Boolean = false,
    val mensajeError: String? = null
) {
    val equipoElegido: Equipo? get() = equiposDisponibles.find { it.id == equipoId }
    val medicionesObligatorias: Boolean get() = estado == EstadoEquipo.BUENO
    val hayCamposConError: Boolean get() = errores.hayErrores() || mediciones.any { it.error != null }
}

class RevisionFormViewModel(
    estadoGuardado: SavedStateHandle,
    private val visitaRepository: VisitaRepository,
    private val equipoRepository: EquipoRepository
) : ViewModel() {

    private val visitaId: Long = checkNotNull(estadoGuardado[Rutas.ARG_VISITA_ID])
    private val revisionId: Long = estadoGuardado[Rutas.ARG_REVISION_ID] ?: ID_NUEVO

    private val _estado = MutableStateFlow(RevisionFormEstado(esEdicion = revisionId != ID_NUEVO))
    val estado: StateFlow<RevisionFormEstado> = _estado.asStateFlow()

    private var cargaDeMedicionesAnteriores: Job? = null

    init {
        viewModelScope.launch {
            if (revisionId == ID_NUEVO) prepararRevisionNueva() else cargarRevisionExistente()
        }
    }

    private suspend fun prepararRevisionNueva() {
        _estado.update { it.copy(equiposDisponibles = equiposSinRevisar(), cargando = false) }
    }

    private suspend fun equiposSinRevisar(): List<Equipo> {
        val visita = visitaRepository.obtenerVisita(visitaId) ?: return emptyList()
        val yaRevisados = visitaRepository.obtenerEquiposRevisados(visitaId)
        return equipoRepository.obtenerEquiposDe(visita.instalacionId).filterNot { it.id in yaRevisados }
    }

    private suspend fun cargarRevisionExistente() {
        val revision = visitaRepository.obtenerRevision(revisionId)
        val equipo = revision?.let { equipoRepository.obtenerEquipo(it.equipoId) }
        if (revision == null || equipo == null) {
            _estado.update { it.copy(cargando = false, mensajeError = "No se encontró la revisión") }
            return
        }
        val valoresGuardados = visitaRepository.obtenerMedicionesDe(revisionId).associate { it.parametro to it.valor }
        _estado.update {
            it.copy(
                equiposDisponibles = listOf(equipo),
                equipoId = equipo.id,
                estado = buscarEstado(revision.estado),
                justificacion = revision.justificacion.orEmpty(),
                fotoUri = revision.fotoUri,
                mediciones = camposDeMedicionPara(equipo).map { campo ->
                    val valorGuardado = valoresGuardados[campo.parametro.codigo]
                    campo.copy(valor = valorGuardado?.let(Validaciones::decimalParaEditar).orEmpty())
                },
                cargando = false
            )
        }
        cargarMedicionesAnteriores(equipo.id)
    }

    // Los campos salen del catálogo según el tipo de equipo: el técnico no los escribe.
    private fun camposDeMedicionPara(equipo: Equipo): List<CampoMedicion> =
        buscarTipo(equipo.tipo)?.parametros?.map { CampoMedicion(it) }.orEmpty()

    fun onEquipoCambia(equipoId: Long) {
        val equipo = _estado.value.equiposDisponibles.find { it.id == equipoId } ?: return
        _estado.update {
            it.copy(
                equipoId = equipoId,
                mediciones = camposDeMedicionPara(equipo),
                errores = it.errores.copy(equipo = null)
            )
        }
        cargarMedicionesAnteriores(equipoId)
    }

    private fun cargarMedicionesAnteriores(equipoId: Long) {
        val codigosDeParametro = _estado.value.mediciones.map { it.parametro.codigo }
        cargaDeMedicionesAnteriores?.cancel()
        cargaDeMedicionesAnteriores = viewModelScope.launch {
            val anteriores = codigosDeParametro.associateWith { codigo ->
                visitaRepository.obtenerMedicionAnterior(equipoId, codigo, visitaId)
            }
            _estado.update { formulario ->
                if (formulario.equipoId != equipoId) return@update formulario
                formulario.copy(mediciones = formulario.mediciones.map { it.copy(anterior = anteriores[it.parametro.codigo]) })
            }
        }
    }

    fun onEstadoCambia(nuevoEstado: EstadoEquipo) {
        _estado.update { formulario ->
            val obligatorias = nuevoEstado == EstadoEquipo.BUENO
            formulario.copy(
                estado = nuevoEstado,
                errores = formulario.errores.copy(
                    estado = null,
                    // Si la justificación está vacía el error se muestra recién al guardar.
                    justificacion = if (formulario.justificacion.isBlank()) null
                    else Validaciones.validarJustificacion(nuevoEstado, formulario.justificacion)
                ),
                mediciones = formulario.mediciones.map { campo ->
                    campo.copy(error = if (campo.valor.isBlank()) null else Validaciones.validarMedicion(campo.valor, obligatorias))
                }
            )
        }
    }

    fun onJustificacionCambia(texto: String) {
        val justificacion = texto.take(Validaciones.MAXIMO_TEXTO)
        _estado.update {
            it.copy(
                justificacion = justificacion,
                errores = it.errores.copy(justificacion = Validaciones.validarJustificacion(it.estado, justificacion))
            )
        }
    }

    fun onMedicionCambia(posicion: Int, texto: String) {
        val valor = Validaciones.limpiarDecimal(texto)
        _estado.update { formulario ->
            formulario.copy(
                mediciones = formulario.mediciones.mapIndexed { indice, campo ->
                    if (indice != posicion) campo
                    else campo.copy(valor = valor, error = Validaciones.validarMedicion(valor, formulario.medicionesObligatorias))
                }
            )
        }
    }

    fun onFotoTomada(uri: String) = _estado.update { it.copy(fotoUri = uri) }

    fun onFotoEliminada() = _estado.update { it.copy(fotoUri = null) }

    fun guardarRevision() {
        val formulario = _estado.value
        if (formulario.guardando) return

        val formularioRevisado = formulario.conTodosLosCamposValidados()
        if (formularioRevisado.hayCamposConError) {
            _estado.value = formularioRevisado.copy(intentosFallidos = formulario.intentosFallidos + 1)
            return
        }
        val equipoId = formulario.equipoId ?: return
        val estadoEquipo = formulario.estado ?: return

        viewModelScope.launch {
            _estado.update { it.copy(guardando = true, mensajeError = null) }
            val revision = Revision(
                id = revisionId,
                visitaId = visitaId,
                equipoId = equipoId,
                estado = estadoEquipo.name,
                justificacion = formulario.justificacion.trim().takeIf { estadoEquipo == EstadoEquipo.MALO },
                fotoUri = formulario.fotoUri
            )
            when (val resultado = visitaRepository.guardarRevision(revision, formulario.medicionesConValor())) {
                is ResultadoOperacion.Exito -> _estado.update { it.copy(guardando = false, guardada = true) }
                is ResultadoOperacion.Error -> _estado.update { it.copy(guardando = false, mensajeError = resultado.mensaje) }
            }
        }
    }
}

private fun RevisionFormEstado.conTodosLosCamposValidados(): RevisionFormEstado = copy(
    errores = RevisionErrores(
        equipo = Validaciones.validarSeleccion(equipoId, "el equipo"),
        estado = Validaciones.validarEstado(estado),
        justificacion = Validaciones.validarJustificacion(estado, justificacion)
    ),
    mediciones = mediciones.map { it.copy(error = Validaciones.validarMedicion(it.valor, medicionesObligatorias)) }
)

private fun RevisionFormEstado.medicionesConValor(): List<Medicion> =
    mediciones.mapNotNull { campo ->
        Validaciones.convertirDecimal(campo.valor)?.let { valor ->
            Medicion(revisionId = ID_NUEVO, parametro = campo.parametro.codigo, valor = valor, unidad = campo.parametro.unidad)
        }
    }
