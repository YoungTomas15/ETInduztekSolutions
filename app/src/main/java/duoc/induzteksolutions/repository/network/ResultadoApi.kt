package duoc.induzteksolutions.repository.network

import kotlinx.coroutines.CancellationException
import retrofit2.Response
import java.io.IOException
import java.net.HttpURLConnection.HTTP_BAD_REQUEST
import java.net.HttpURLConnection.HTTP_CONFLICT
import java.net.HttpURLConnection.HTTP_INTERNAL_ERROR
import java.net.HttpURLConnection.HTTP_NOT_FOUND
import java.net.HttpURLConnection.HTTP_UNAUTHORIZED

const val CODIGO_RESPUESTA_INESPERADA = -1

/** Resultado de cualquier llamada a una API. Cada subclase sabe explicar su propio mensaje. */
sealed class ResultadoApi<out T> {
    abstract val mensaje: String

    data class Exito<T>(val datos: T) : ResultadoApi<T>() {
        override val mensaje = "Operación exitosa"
    }

    /** El servidor respondió, pero con un código de error HTTP. */
    data class ErrorServidor(val codigo: Int) : ResultadoApi<Nothing>() {
        override val mensaje = when (codigo) {
            HTTP_BAD_REQUEST -> "Datos inválidos"
            HTTP_UNAUTHORIZED -> "Credenciales inválidas"
            HTTP_NOT_FOUND -> "Recurso no encontrado en el servidor"
            HTTP_CONFLICT -> "Ya existe un registro con esos datos"
            CODIGO_RESPUESTA_INESPERADA -> "Respuesta inesperada del servidor"
            in HTTP_INTERNAL_ERROR..599 -> "Error interno del servidor ($codigo)"
            else -> "El servidor rechazó la petición ($codigo)"
        }

        val sonCredencialesInvalidas: Boolean get() = codigo == HTTP_UNAUTHORIZED
        val noExisteEnServidor: Boolean get() = codigo == HTTP_NOT_FOUND
    }

    /** No se pudo llegar al servidor: sin internet, servidor apagado o tiempo agotado. */
    data object SinConexion : ResultadoApi<Nothing>() {
        override val mensaje = "Sin conexión con el servidor"
    }
}

suspend fun <T> llamarApi(llamada: suspend () -> Response<T>): ResultadoApi<T> =
    traducirErroresDeRed {
        val respuesta = llamada()
        val cuerpo = respuesta.body()
        if (respuesta.isSuccessful && cuerpo != null) ResultadoApi.Exito(cuerpo)
        else ResultadoApi.ErrorServidor(respuesta.code())
    }

/** Para DELETE: el servidor responde 204 sin cuerpo, y eso también es un éxito. */
suspend fun llamarApiSinRespuesta(llamada: suspend () -> Response<Unit>): ResultadoApi<Unit> =
    traducirErroresDeRed {
        val respuesta = llamada()
        if (respuesta.isSuccessful) ResultadoApi.Exito(Unit)
        else ResultadoApi.ErrorServidor(respuesta.code())
    }

private inline fun <T> traducirErroresDeRed(llamada: () -> ResultadoApi<T>): ResultadoApi<T> =
    try {
        llamada()
    } catch (cancelacion: CancellationException) {
        // Salir de la pantalla cancela la corrutina: no es un error que haya que mostrar.
        throw cancelacion
    } catch (sinRed: IOException) {
        ResultadoApi.SinConexion
    } catch (respuestaIlegible: Exception) {
        ResultadoApi.ErrorServidor(CODIGO_RESPUESTA_INESPERADA)
    }
