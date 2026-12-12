package duoc.induzteksolutions

import duoc.induzteksolutions.repository.TecnicoRepository
import duoc.induzteksolutions.repository.data.TecnicoDao
import duoc.induzteksolutions.repository.models.Tecnico
import duoc.induzteksolutions.repository.network.ApiService
import duoc.induzteksolutions.repository.network.LoginRequest
import duoc.induzteksolutions.repository.network.TecnicoRemoto
import duoc.induzteksolutions.repository.network.TecnicoRequest
import duoc.induzteksolutions.repository.network.VisitaRemota
import kotlinx.coroutines.runBlocking
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.io.IOException

/**
 * El repositorio se prueba sin servidor ni base de datos: ApiService y TecnicoDao son interfaces,
 * así que se reemplazan por versiones falsas que viven en memoria.
 */
class TecnicoRepositoryTest {

    private val ana = TecnicoRemoto(id = 1, nombre = "Ana Rojas", email = "ana@induztek.cl")
    private val api = ApiFalsa()
    private val tecnicoDao = TecnicoDaoEnMemoria()
    private val repositorio = TecnicoRepository(api, tecnicoDao)

    @Test
    fun loginEnLineaGuardaCopiaLocalSinExponerLaClaveEnLaSesion() = runBlocking {
        api.respuestaLogin = { Response.success(ana) }

        val ingreso = repositorio.iniciarSesion("ana@induztek.cl", "clave123")

        val sesion = repositorio.sesion.value
        assertTrue(ingreso)
        assertTrue(sesion!!.conectadoAlServidor)
        assertEquals("", sesion.tecnico.clave)
        assertEquals("clave123", tecnicoDao.tecnicos[1]?.clave)
    }

    @Test
    fun sinConexionSeValidaContraLaCopiaLocal() = runBlocking {
        tecnicoDao.tecnicos[1] = Tecnico(1, "Ana Rojas", "ana@induztek.cl", "clave123")
        api.respuestaLogin = { throw IOException("Servidor apagado") }

        val ingreso = repositorio.iniciarSesion("ana@induztek.cl", "clave123")

        assertTrue(ingreso)
        assertFalse(repositorio.sesion.value!!.conectadoAlServidor)
    }

    @Test
    fun siElServidorRechazaLaClaveNoSeUsaLaCopiaLocal() = runBlocking {
        tecnicoDao.tecnicos[1] = Tecnico(1, "Ana Rojas", "ana@induztek.cl", "claveAntigua")
        api.respuestaLogin = { Response.error(401, "{}".toResponseBody()) }

        val ingreso = repositorio.iniciarSesion("ana@induztek.cl", "claveAntigua")

        assertFalse(ingreso)
        assertNull(repositorio.sesion.value)
    }

    @Test
    fun crearTecnicoLoCopiaEnRoomParaElLoginSinConexion() = runBlocking {
        api.respuestaCrear = { Response.success(201, TecnicoRemoto(5, "Luis Soto", "luis@induztek.cl")) }

        repositorio.crearTecnico(TecnicoRequest("Luis Soto", "luis@induztek.cl", "secreta1"))

        assertEquals(Tecnico(5, "Luis Soto", "luis@induztek.cl", "secreta1"), tecnicoDao.tecnicos[5])
    }

    @Test
    fun editarSinClaveMantieneLaClaveLocal() = runBlocking {
        tecnicoDao.tecnicos[5] = Tecnico(5, "Luis Soto", "luis@induztek.cl", "secreta1")
        api.respuestaActualizar = { Response.success(TecnicoRemoto(5, "Luis Soto P.", "luis@induztek.cl")) }

        repositorio.actualizarTecnico(5, TecnicoRequest("Luis Soto P.", "luis@induztek.cl", clave = null))

        assertEquals(Tecnico(5, "Luis Soto P.", "luis@induztek.cl", "secreta1"), tecnicoDao.tecnicos[5])
    }

    @Test
    fun eliminarTecnicoBorraTambienLaCopiaLocal() = runBlocking {
        tecnicoDao.tecnicos[5] = Tecnico(5, "Luis Soto", "luis@induztek.cl", "secreta1")
        api.respuestaEliminar = { Response.success(204, Unit) }

        repositorio.eliminarTecnico(5)

        assertNull(tecnicoDao.tecnicos[5])
    }

    @Test
    fun siElServidorFallaAlEliminarSeConservaLaCopiaLocal() = runBlocking {
        tecnicoDao.tecnicos[5] = Tecnico(5, "Luis Soto", "luis@induztek.cl", "secreta1")
        api.respuestaEliminar = { throw IOException("Servidor apagado") }

        repositorio.eliminarTecnico(5)

        assertEquals("secreta1", tecnicoDao.tecnicos[5]?.clave)
    }
}

private class TecnicoDaoEnMemoria : TecnicoDao {
    val tecnicos = mutableMapOf<Long, Tecnico>()

    override suspend fun buscarPorCredenciales(email: String, clave: String): Tecnico? =
        tecnicos.values.find { it.email == email && it.clave == clave }

    override suspend fun obtenerPorId(tecnicoId: Long): Tecnico? = tecnicos[tecnicoId]

    override suspend fun guardar(tecnico: Tecnico) {
        tecnicos[tecnico.id] = tecnico
    }

    override suspend fun eliminar(tecnicoId: Long) {
        tecnicos.remove(tecnicoId)
    }
}

private class ApiFalsa : ApiService {
    var respuestaLogin: () -> Response<TecnicoRemoto> = { error("Login no configurado en la prueba") }
    var respuestaCrear: () -> Response<TecnicoRemoto> = { error("Crear no configurado en la prueba") }
    var respuestaActualizar: () -> Response<TecnicoRemoto> = { error("Actualizar no configurado en la prueba") }
    var respuestaEliminar: () -> Response<Unit> = { error("Eliminar no configurado en la prueba") }

    override suspend fun login(credenciales: LoginRequest) = respuestaLogin()
    override suspend fun crearTecnico(tecnico: TecnicoRequest) = respuestaCrear()
    override suspend fun actualizarTecnico(tecnicoId: Long, tecnico: TecnicoRequest) = respuestaActualizar()
    override suspend fun eliminarTecnico(tecnicoId: Long) = respuestaEliminar()

    override suspend fun obtenerTecnicos(): Response<List<TecnicoRemoto>> = noSeUsaEnEstasPruebas()
    override suspend fun obtenerVisitas(): Response<List<VisitaRemota>> = noSeUsaEnEstasPruebas()
    override suspend fun enviarVisita(visita: VisitaRemota): Response<VisitaRemota> = noSeUsaEnEstasPruebas()
    override suspend fun actualizarVisita(idServidor: Long, visita: VisitaRemota): Response<VisitaRemota> =
        noSeUsaEnEstasPruebas()
    override suspend fun eliminarVisita(idServidor: Long): Response<Unit> = noSeUsaEnEstasPruebas()

    private fun noSeUsaEnEstasPruebas(): Nothing = throw UnsupportedOperationException()
}
