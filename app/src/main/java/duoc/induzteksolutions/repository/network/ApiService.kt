package duoc.induzteksolutions.repository.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/** Endpoints del backend propio (carpeta backend/). Retrofit genera la implementación. */
interface ApiService {

    @POST("api/tecnicos/login")
    suspend fun login(@Body credenciales: LoginRequest): Response<TecnicoRemoto>

    @GET("api/tecnicos")
    suspend fun obtenerTecnicos(): Response<List<TecnicoRemoto>>

    @POST("api/tecnicos")
    suspend fun crearTecnico(@Body tecnico: TecnicoRequest): Response<TecnicoRemoto>

    @PUT("api/tecnicos/{id}")
    suspend fun actualizarTecnico(@Path("id") tecnicoId: Long, @Body tecnico: TecnicoRequest): Response<TecnicoRemoto>

    @DELETE("api/tecnicos/{id}")
    suspend fun eliminarTecnico(@Path("id") tecnicoId: Long): Response<Unit>

    @GET("api/visitas")
    suspend fun obtenerVisitas(): Response<List<VisitaRemota>>

    @POST("api/visitas")
    suspend fun enviarVisita(@Body visita: VisitaRemota): Response<VisitaRemota>

    @PUT("api/visitas/{id}")
    suspend fun actualizarVisita(@Path("id") idServidor: Long, @Body visita: VisitaRemota): Response<VisitaRemota>

    @DELETE("api/visitas/{id}")
    suspend fun eliminarVisita(@Path("id") idServidor: Long): Response<Unit>
}
