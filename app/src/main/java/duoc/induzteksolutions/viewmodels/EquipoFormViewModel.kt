package duoc.induzteksolutions.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import duoc.induzteksolutions.navegations.Rutas
import duoc.induzteksolutions.repository.ClienteRepository
import duoc.induzteksolutions.repository.EquipoRepository
import duoc.induzteksolutions.repository.ResultadoOperacion
import duoc.induzteksolutions.repository.models.Cliente
import duoc.induzteksolutions.repository.models.Equipo
import duoc.induzteksolutions.repository.models.ID_NUEVO
import duoc.induzteksolutions.repository.models.Instalacion
import duoc.induzteksolutions.repository.models.TipoEquipo
import duoc.induzteksolutions.repository.models.buscarTipo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EquipoErrores(
    val codigo: String? = null,
    val tipo: String? = null,
    val marca: String? = null,
    val modelo: String? = null,
    val cliente: String? = null,
    val instalacion: String? = null
) {
    fun hayErrores(): Boolean = listOf(codigo, tipo, marca, modelo, cliente, instalacion).any { it != null }
}

data class EquipoFormEstado(
    val esEdicion: Boolean = false,
    val codigo: String = "",
    val tipo: TipoEquipo? = null,
    val marca: String = "",
    val modelo: String = "",
    val clienteId: Long? = null,
    val instalacionId: Long? = null,
    val instalaciones: List<Instalacion> = emptyList(),
    val tipoBloqueado: Boolean = false,
    val cargando: Boolean = true,
    val errores: EquipoErrores = EquipoErrores(),
    val guardando: Boolean = false,
    val intentosFallidos: Int = 0,
    val guardado: Boolean = false,
    val mensajeError: String? = null
)

class EquipoFormViewModel(
    estadoGuardado: SavedStateHandle,
    private val equipoRepository: EquipoRepository,
    private val clienteRepository: ClienteRepository
) : ViewModel() {

    private val equipoId: Long = estadoGuardado[Rutas.ARG_EQUIPO_ID] ?: ID_NUEVO

    val clientes: StateFlow<List<Cliente>> = estadoDesde(clienteRepository.clientes, valorInicial = emptyList())

    private val _estado = MutableStateFlow(EquipoFormEstado(esEdicion = equipoId != ID_NUEVO))
    val estado: StateFlow<EquipoFormEstado> = _estado.asStateFlow()

    init {
        if (equipoId == ID_NUEVO) _estado.update { it.copy(cargando = false) }
        else cargarEquipoExistente()
    }

    private fun cargarEquipoExistente() = viewModelScope.launch {
        val equipo = equipoRepository.obtenerEquipo(equipoId)
        if (equipo == null) {
            _estado.update { it.copy(cargando = false, mensajeError = "No se encontró el equipo") }
            return@launch
        }
        val instalacion = clienteRepository.obtenerInstalacion(equipo.instalacionId)
        _estado.update {
            it.copy(
                codigo = equipo.codigo,
                tipo = buscarTipo(equipo.tipo),
                marca = equipo.marca,
                modelo = equipo.modelo,
                clienteId = instalacion?.clienteId,
                instalacionId = equipo.instalacionId,
                instalaciones = instalacion?.let { clienteRepository.obtenerInstalacionesDe(it.clienteId) }.orEmpty(),
                // Cambiar el tipo dejaría pruebas antiguas con parámetros que el nuevo tipo no mide.
                tipoBloqueado = equipoRepository.tienePruebasRegistradas(equipoId),
                cargando = false
            )
        }
    }

    fun onCodigoCambia(codigo: String) {
        val codigoNormalizado = codigo.uppercase().replace(" ", "").take(LARGO_MAXIMO_CODIGO)
        _estado.update {
            it.copy(codigo = codigoNormalizado, errores = it.errores.copy(codigo = Validaciones.validarCodigoEquipo(codigoNormalizado)))
        }
    }

    fun onTipoCambia(tipo: TipoEquipo) = _estado.update { it.copy(tipo = tipo, errores = it.errores.copy(tipo = null)) }

    fun onMarcaCambia(marca: String) = _estado.update {
        it.copy(marca = marca, errores = it.errores.copy(marca = Validaciones.validarTextoObligatorio(marca, "la marca")))
    }

    fun onModeloCambia(modelo: String) = _estado.update {
        it.copy(modelo = modelo, errores = it.errores.copy(modelo = Validaciones.validarTextoObligatorio(modelo, "el modelo")))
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

    fun onInstalacionCambia(instalacionId: Long) =
        _estado.update { it.copy(instalacionId = instalacionId, errores = it.errores.copy(instalacion = null)) }

    fun guardarEquipo() {
        val formulario = _estado.value
        if (formulario.guardando) return

        val errores = EquipoErrores(
            codigo = Validaciones.validarCodigoEquipo(formulario.codigo),
            tipo = if (formulario.tipo == null) "Selecciona el tipo de equipo" else null,
            marca = Validaciones.validarTextoObligatorio(formulario.marca, "la marca"),
            modelo = Validaciones.validarTextoObligatorio(formulario.modelo, "el modelo"),
            cliente = Validaciones.validarSeleccion(formulario.clienteId, "el cliente"),
            instalacion = Validaciones.validarSeleccion(formulario.instalacionId, "la instalación")
        )
        if (errores.hayErrores()) {
            _estado.update { it.copy(errores = errores, intentosFallidos = it.intentosFallidos + 1) }
            return
        }
        val equipo = Equipo(
            id = equipoId,
            instalacionId = formulario.instalacionId ?: return,
            codigo = formulario.codigo,
            tipo = formulario.tipo?.name ?: return,
            marca = formulario.marca.trim(),
            modelo = formulario.modelo.trim()
        )
        viewModelScope.launch {
            _estado.update { it.copy(guardando = true, mensajeError = null) }
            when (val resultado = equipoRepository.guardarEquipo(equipo)) {
                is ResultadoOperacion.Exito -> _estado.update { it.copy(guardando = false, guardado = true) }
                is ResultadoOperacion.Error -> _estado.update { it.copy(guardando = false, mensajeError = resultado.mensaje) }
            }
        }
    }

    private companion object {
        const val LARGO_MAXIMO_CODIGO = 8
    }
}
