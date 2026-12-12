package duoc.induzteksolutions

import duoc.induzteksolutions.repository.network.ResultadoApi
import duoc.induzteksolutions.repository.network.llamarApi
import duoc.induzteksolutions.repository.network.llamarApiSinRespuesta
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.io.IOException

/** Se fabrican respuestas de Retrofit (sin servidor) y se revisa cómo las traduce la app. */
class ResultadoApiTest {

    private fun cuerpoJsonVacio() = "{}".toResponseBody("application/json".toMediaTypeOrNull())

    @Test
    fun respuesta200EsExito() = runBlocking {
        val resultado = llamarApi { Response.success("ok") }
        assertEquals(ResultadoApi.Exito("ok"), resultado)
    }

    @Test
    fun respuesta401EsCredencialesInvalidas() = runBlocking {
        val resultado = llamarApi<String> { Response.error(401, cuerpoJsonVacio()) }
        assertEquals(ResultadoApi.ErrorServidor(401), resultado)
        assertEquals("Credenciales inválidas", resultado.mensaje)
    }

    @Test
    fun respuesta409AvisaQueElRegistroYaExiste() = runBlocking {
        val resultado = llamarApi<String> { Response.error(409, cuerpoJsonVacio()) }
        assertEquals("Ya existe un registro con esos datos", resultado.mensaje)
    }

    @Test
    fun respuesta404IndicaQueNoExisteEnElServidor() = runBlocking {
        val resultado = llamarApi<String> { Response.error(404, cuerpoJsonVacio()) }
        assertTrue((resultado as ResultadoApi.ErrorServidor).noExisteEnServidor)
    }

    @Test
    fun sinInternetEsSinConexion() = runBlocking {
        val resultado = llamarApi<String> { throw IOException("Servidor apagado") }
        assertTrue(resultado is ResultadoApi.SinConexion)
    }

    @Test
    fun deleteQueResponde204SinCuerpoEsExito() = runBlocking {
        val resultado = llamarApiSinRespuesta { Response.success(204, Unit) }
        assertEquals(ResultadoApi.Exito(Unit), resultado)
    }

    @Test
    fun deleteDeUnRegistroInexistenteEsError404() = runBlocking {
        val resultado = llamarApiSinRespuesta { Response.error(404, cuerpoJsonVacio()) }
        assertEquals(ResultadoApi.ErrorServidor(404), resultado)
    }
}
