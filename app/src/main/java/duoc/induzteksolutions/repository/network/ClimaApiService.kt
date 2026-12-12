package duoc.induzteksolutions.repository.network

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

// API pública Open-Meteo (sin API key). Tiene su propia instancia de Retrofit para no mezclarse
// con el backend propio. La humedad del lugar influye en la resistencia de aislamiento medida.
interface ClimaApiService {

    @GET("v1/forecast")
    suspend fun climaActual(
        @Query("latitude") latitud: Double,
        @Query("longitude") longitud: Double,
        @Query("current") variables: String = "temperature_2m,relative_humidity_2m"
    ): Response<ClimaRespuesta>
}
