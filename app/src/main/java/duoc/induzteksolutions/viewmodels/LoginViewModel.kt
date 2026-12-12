package duoc.induzteksolutions.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import duoc.induzteksolutions.repository.Sesion
import duoc.induzteksolutions.repository.TecnicoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginFormulario(
    val email: String = "",
    val clave: String = "",
    val cargando: Boolean = false,
    val error: String? = null
)

class LoginViewModel(private val tecnicoRepository: TecnicoRepository) : ViewModel() {

    private val _formulario = MutableStateFlow(LoginFormulario())
    val formulario: StateFlow<LoginFormulario> = _formulario.asStateFlow()

    val sesion: StateFlow<Sesion?> = tecnicoRepository.sesion

    fun onEmailCambia(email: String) = _formulario.update { it.copy(email = email.trim(), error = null) }

    fun onClaveCambia(clave: String) = _formulario.update { it.copy(clave = clave, error = null) }

    fun ingresar() {
        val datosIngresados = _formulario.value
        val errorDeFormato = Validaciones.validarEmail(datosIngresados.email)
            ?: Validaciones.validarClave(datosIngresados.clave)
        if (errorDeFormato != null) {
            _formulario.update { it.copy(error = errorDeFormato) }
            return
        }
        viewModelScope.launch {
            _formulario.update { it.copy(cargando = true, error = null) }
            val sesionIniciada = tecnicoRepository.iniciarSesion(datosIngresados.email, datosIngresados.clave)
            _formulario.update {
                if (sesionIniciada) it.copy(cargando = false, clave = "")
                else it.copy(cargando = false, error = "Credenciales inválidas")
            }
        }
    }

    fun cerrarSesion() = tecnicoRepository.cerrarSesion()
}
