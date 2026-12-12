package duoc.induzteksolutions.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import duoc.induzteksolutions.repository.ClienteRepository
import duoc.induzteksolutions.repository.ResultadoOperacion
import duoc.induzteksolutions.repository.models.Cliente
import duoc.induzteksolutions.repository.models.ClienteConInstalaciones
import duoc.induzteksolutions.repository.models.ID_NUEVO
import duoc.induzteksolutions.repository.models.Instalacion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ClienteFormulario(
    val id: Long = ID_NUEVO,
    val nombre: String = "",
    val rut: String = "",
    val errorNombre: String? = null,
    val errorRut: String? = null
) {
    val esEdicion: Boolean get() = id != ID_NUEVO
}

data class InstalacionFormulario(
    val id: Long = ID_NUEVO,
    val clienteId: Long,
    val nombre: String = "",
    val direccion: String = "",
    val latitud: String = "",
    val longitud: String = "",
    val errorNombre: String? = null,
    val errorDireccion: String? = null,
    val errorLatitud: String? = null,
    val errorLongitud: String? = null
) {
    val esEdicion: Boolean get() = id != ID_NUEVO
}

class ClienteViewModel(private val clienteRepository: ClienteRepository) : ViewModel() {

    val clientes: StateFlow<List<ClienteConInstalaciones>> =
        estadoDesde(clienteRepository.clientesConInstalaciones, valorInicial = emptyList())

    private val _clienteEnEdicion = MutableStateFlow<ClienteFormulario?>(null)
    val clienteEnEdicion: StateFlow<ClienteFormulario?> = _clienteEnEdicion.asStateFlow()

    private val _instalacionEnEdicion = MutableStateFlow<InstalacionFormulario?>(null)
    val instalacionEnEdicion: StateFlow<InstalacionFormulario?> = _instalacionEnEdicion.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    fun limpiarMensaje() {
        _mensaje.value = null
    }

    // ---------------- Clientes ----------------

    fun nuevoCliente() {
        _clienteEnEdicion.value = ClienteFormulario()
    }

    fun editarCliente(cliente: Cliente) {
        _clienteEnEdicion.value = ClienteFormulario(id = cliente.id, nombre = cliente.nombre, rut = cliente.rut)
    }

    fun cerrarFormularioCliente() {
        _clienteEnEdicion.value = null
    }

    fun onNombreClienteCambia(nombre: String) = _clienteEnEdicion.update {
        it?.copy(nombre = nombre, errorNombre = Validaciones.validarTextoObligatorio(nombre, "el nombre"))
    }

    fun onRutCambia(rut: String) = _clienteEnEdicion.update {
        it?.copy(rut = rut.uppercase().trim(), errorRut = null)
    }

    fun guardarCliente() {
        val formulario = _clienteEnEdicion.value ?: return
        val revisado = formulario.copy(
            errorNombre = Validaciones.validarTextoObligatorio(formulario.nombre, "el nombre"),
            errorRut = Validaciones.validarRut(formulario.rut)
        )
        if (revisado.errorNombre != null || revisado.errorRut != null) {
            _clienteEnEdicion.value = revisado
            return
        }
        val cliente = Cliente(id = formulario.id, nombre = formulario.nombre.trim(), rut = formulario.rut)
        viewModelScope.launch {
            val resultado = clienteRepository.guardarCliente(cliente)
            mostrarResultado(resultado, mensajeDeExito = "Cliente guardado")
            if (resultado is ResultadoOperacion.Exito) _clienteEnEdicion.value = null
        }
    }

    fun eliminarCliente(cliente: Cliente) {
        viewModelScope.launch {
            mostrarResultado(clienteRepository.eliminarCliente(cliente), mensajeDeExito = "Cliente eliminado")
        }
    }

    // ---------------- Instalaciones ----------------

    fun nuevaInstalacion(clienteId: Long) {
        _instalacionEnEdicion.value = InstalacionFormulario(clienteId = clienteId)
    }

    fun editarInstalacion(instalacion: Instalacion) {
        _instalacionEnEdicion.value = InstalacionFormulario(
            id = instalacion.id,
            clienteId = instalacion.clienteId,
            nombre = instalacion.nombre,
            direccion = instalacion.direccion,
            latitud = Validaciones.decimalParaEditar(instalacion.latitud),
            longitud = Validaciones.decimalParaEditar(instalacion.longitud)
        )
    }

    fun cerrarFormularioInstalacion() {
        _instalacionEnEdicion.value = null
    }

    fun onNombreInstalacionCambia(nombre: String) = _instalacionEnEdicion.update {
        it?.copy(nombre = nombre, errorNombre = Validaciones.validarTextoObligatorio(nombre, "el nombre"))
    }

    fun onDireccionCambia(direccion: String) = _instalacionEnEdicion.update {
        it?.copy(direccion = direccion, errorDireccion = Validaciones.validarTextoObligatorio(direccion, "la dirección"))
    }

    fun onLatitudCambia(texto: String) = _instalacionEnEdicion.update {
        val latitud = Validaciones.limpiarDecimal(texto, permitirNegativo = true)
        it?.copy(latitud = latitud, errorLatitud = Validaciones.validarLatitud(latitud))
    }

    fun onLongitudCambia(texto: String) = _instalacionEnEdicion.update {
        val longitud = Validaciones.limpiarDecimal(texto, permitirNegativo = true)
        it?.copy(longitud = longitud, errorLongitud = Validaciones.validarLongitud(longitud))
    }

    fun guardarInstalacion() {
        val formulario = _instalacionEnEdicion.value ?: return
        val revisado = formulario.copy(
            errorNombre = Validaciones.validarTextoObligatorio(formulario.nombre, "el nombre"),
            errorDireccion = Validaciones.validarTextoObligatorio(formulario.direccion, "la dirección"),
            errorLatitud = Validaciones.validarLatitud(formulario.latitud),
            errorLongitud = Validaciones.validarLongitud(formulario.longitud)
        )
        val hayErrores = listOf(revisado.errorNombre, revisado.errorDireccion, revisado.errorLatitud, revisado.errorLongitud)
            .any { it != null }
        if (hayErrores) {
            _instalacionEnEdicion.value = revisado
            return
        }
        val instalacion = Instalacion(
            id = formulario.id,
            clienteId = formulario.clienteId,
            nombre = formulario.nombre.trim(),
            direccion = formulario.direccion.trim(),
            latitud = Validaciones.convertirDecimal(formulario.latitud) ?: return,
            longitud = Validaciones.convertirDecimal(formulario.longitud) ?: return
        )
        viewModelScope.launch {
            val resultado = clienteRepository.guardarInstalacion(instalacion)
            mostrarResultado(resultado, mensajeDeExito = "Instalación guardada")
            if (resultado is ResultadoOperacion.Exito) _instalacionEnEdicion.value = null
        }
    }

    fun eliminarInstalacion(instalacion: Instalacion) {
        viewModelScope.launch {
            mostrarResultado(clienteRepository.eliminarInstalacion(instalacion), mensajeDeExito = "Instalación eliminada")
        }
    }

    private fun mostrarResultado(resultado: ResultadoOperacion<Unit>, mensajeDeExito: String) {
        _mensaje.value = when (resultado) {
            is ResultadoOperacion.Exito -> mensajeDeExito
            is ResultadoOperacion.Error -> resultado.mensaje
        }
    }
}
