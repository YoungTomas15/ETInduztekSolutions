package duoc.induzteksolutions.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import duoc.induzteksolutions.repository.TecnicoRepository
import duoc.induzteksolutions.repository.models.ID_NUEVO
import duoc.induzteksolutions.repository.network.ResultadoApi
import duoc.induzteksolutions.repository.network.TecnicoRemoto
import duoc.induzteksolutions.repository.network.TecnicoRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TecnicoFormulario(
    val id: Long = ID_NUEVO,
    val nombre: String = "",
    val email: String = "",
    val clave: String = "",
    val errorNombre: String? = null,
    val errorEmail: String? = null,
    val errorClave: String? = null,
    val guardando: Boolean = false,
    val mensajeError: String? = null
) {
    val esEdicion: Boolean get() = id != ID_NUEVO
    val hayErrores: Boolean get() = listOf(errorNombre, errorEmail, errorClave).any { it != null }
}

/** CRUD de técnicos contra el servidor: GET, POST, PUT y DELETE en /api/tecnicos. */
class TecnicoViewModel(private val tecnicoRepository: TecnicoRepository) : ViewModel() {

    private val _tecnicos = MutableStateFlow<EstadoRemoto<List<TecnicoRemoto>>>(EstadoRemoto.Cargando)
    val tecnicos: StateFlow<EstadoRemoto<List<TecnicoRemoto>>> = _tecnicos.asStateFlow()

    private val _formulario = MutableStateFlow<TecnicoFormulario?>(null)
    val formulario: StateFlow<TecnicoFormulario?> = _formulario.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    val idTecnicoConectado: Long? get() = tecnicoRepository.sesion.value?.tecnico?.id

    init {
        cargarTecnicos()
    }

    fun cargarTecnicos() {
        viewModelScope.launch {
            _tecnicos.value = EstadoRemoto.Cargando
            _tecnicos.value = tecnicoRepository.obtenerTecnicos().comoEstadoRemoto()
        }
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }

    fun nuevoTecnico() {
        _formulario.value = TecnicoFormulario()
    }

    fun editarTecnico(tecnico: TecnicoRemoto) {
        _formulario.value = TecnicoFormulario(id = tecnico.id, nombre = tecnico.nombre, email = tecnico.email)
    }

    fun cerrarFormulario() {
        _formulario.value = null
    }

    fun onNombreCambia(nombre: String) = _formulario.update {
        it?.copy(nombre = nombre, errorNombre = Validaciones.validarTextoObligatorio(nombre, "el nombre"))
    }

    fun onEmailCambia(email: String) = _formulario.update {
        it?.copy(email = email.trim(), errorEmail = null)
    }

    fun onClaveCambia(clave: String) = _formulario.update {
        it?.copy(clave = clave, errorClave = null)
    }

    fun guardarTecnico() {
        val formulario = _formulario.value ?: return
        if (formulario.guardando) return
        val revisado = formulario.copy(
            errorNombre = Validaciones.validarTextoObligatorio(formulario.nombre, "el nombre"),
            errorEmail = Validaciones.validarEmail(formulario.email),
            errorClave = Validaciones.validarClaveNueva(formulario.clave, obligatoria = !formulario.esEdicion)
        )
        if (revisado.hayErrores) {
            _formulario.value = revisado
            return
        }
        val datos = TecnicoRequest(
            nombre = formulario.nombre.trim(),
            email = formulario.email,
            clave = formulario.clave.ifBlank { null }
        )
        viewModelScope.launch {
            _formulario.update { it?.copy(guardando = true, mensajeError = null) }
            val resultado =
                if (formulario.esEdicion) tecnicoRepository.actualizarTecnico(formulario.id, datos)
                else tecnicoRepository.crearTecnico(datos)
            when (resultado) {
                is ResultadoApi.Exito -> {
                    _formulario.value = null
                    _mensaje.value = if (formulario.esEdicion) "Técnico actualizado" else "Técnico creado"
                    cargarTecnicos()
                }
                is ResultadoApi.ErrorServidor, ResultadoApi.SinConexion ->
                    _formulario.update { it?.copy(guardando = false, mensajeError = resultado.mensaje) }
            }
        }
    }

    fun eliminarTecnico(tecnico: TecnicoRemoto) {
        if (tecnico.id == idTecnicoConectado) {
            _mensaje.value = "No puedes eliminar el usuario con el que iniciaste sesión"
            return
        }
        viewModelScope.launch {
            when (val resultado = tecnicoRepository.eliminarTecnico(tecnico.id)) {
                is ResultadoApi.Exito -> {
                    _mensaje.value = "Técnico eliminado"
                    cargarTecnicos()
                }
                is ResultadoApi.ErrorServidor, ResultadoApi.SinConexion ->
                    _mensaje.value = "No se pudo eliminar: ${resultado.mensaje}"
            }
        }
    }
}
