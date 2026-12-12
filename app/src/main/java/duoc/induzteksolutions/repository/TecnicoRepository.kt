package duoc.induzteksolutions.repository

import duoc.induzteksolutions.repository.data.TecnicoDao
import duoc.induzteksolutions.repository.models.Tecnico
import duoc.induzteksolutions.repository.network.ApiService
import duoc.induzteksolutions.repository.network.LoginRequest
import duoc.induzteksolutions.repository.network.ResultadoApi
import duoc.induzteksolutions.repository.network.TecnicoRemoto
import duoc.induzteksolutions.repository.network.TecnicoRequest
import duoc.induzteksolutions.repository.network.llamarApi
import duoc.induzteksolutions.repository.network.llamarApiSinRespuesta
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class Sesion(
    val tecnico: Tecnico,
    val conectadoAlServidor: Boolean
)

/**
 * Los técnicos viven en el servidor. Cada cambio exitoso se copia en Room para que el técnico
 * pueda iniciar sesión en terreno, sin señal.
 */
class TecnicoRepository(
    private val api: ApiService,
    private val tecnicoDao: TecnicoDao
) {
    private val _sesion = MutableStateFlow<Sesion?>(null)
    val sesion: StateFlow<Sesion?> = _sesion.asStateFlow()

    /** Primero pregunta al servidor; si no hay conexión, valida con la copia local. */
    suspend fun iniciarSesion(email: String, clave: String): Boolean {
        val sesionNueva = when (val respuesta = llamarApi { api.login(LoginRequest(email, clave)) }) {
            is ResultadoApi.Exito -> {
                tecnicoDao.guardar(respuesta.datos.comoTecnicoLocal(clave))
                Sesion(respuesta.datos.comoTecnicoLocal(clave = ""), conectadoAlServidor = true)
            }
            is ResultadoApi.ErrorServidor ->
                if (respuesta.sonCredencialesInvalidas) null else sesionSinConexion(email, clave)
            ResultadoApi.SinConexion -> sesionSinConexion(email, clave)
        }
        _sesion.value = sesionNueva
        return sesionNueva != null
    }

    fun cerrarSesion() {
        _sesion.value = null
    }

    private suspend fun sesionSinConexion(email: String, clave: String): Sesion? =
        tecnicoDao.buscarPorCredenciales(email, clave)
            ?.let { tecnicoLocal -> Sesion(tecnicoLocal.copy(clave = ""), conectadoAlServidor = false) }

    suspend fun obtenerTecnicos(): ResultadoApi<List<TecnicoRemoto>> = llamarApi { api.obtenerTecnicos() }

    suspend fun crearTecnico(tecnico: TecnicoRequest): ResultadoApi<TecnicoRemoto> {
        val resultado = llamarApi { api.crearTecnico(tecnico) }
        if (resultado is ResultadoApi.Exito) {
            tecnicoDao.guardar(resultado.datos.comoTecnicoLocal(tecnico.clave.orEmpty()))
        }
        return resultado
    }

    suspend fun actualizarTecnico(tecnicoId: Long, cambios: TecnicoRequest): ResultadoApi<TecnicoRemoto> {
        val resultado = llamarApi { api.actualizarTecnico(tecnicoId, cambios) }
        if (resultado is ResultadoApi.Exito) {
            val claveVigente = cambios.clave?.takeIf { it.isNotBlank() }
                ?: tecnicoDao.obtenerPorId(tecnicoId)?.clave.orEmpty()
            tecnicoDao.guardar(resultado.datos.comoTecnicoLocal(claveVigente))
        }
        return resultado
    }

    suspend fun eliminarTecnico(tecnicoId: Long): ResultadoApi<Unit> {
        val resultado = llamarApiSinRespuesta { api.eliminarTecnico(tecnicoId) }
        if (resultado is ResultadoApi.Exito) tecnicoDao.eliminar(tecnicoId)
        return resultado
    }
}

private fun TecnicoRemoto.comoTecnicoLocal(clave: String) = Tecnico(id, nombre, email, clave)
