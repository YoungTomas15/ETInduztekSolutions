package duoc.induzteksolutions.repository.network

import duoc.induzteksolutions.BuildConfig
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private val URL_BACKEND = BuildConfig.BASE_URL
    private const val URL_CLIMA = "https://api.open-meteo.com/"

    // Esperas cortas: en terreno puede no haber señal y la app no debe quedarse pegada.
    private val clienteHttp = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    val api: ApiService by lazy { crearServicio(URL_BACKEND, ApiService::class.java) }

    val clima: ClimaApiService by lazy { crearServicio(URL_CLIMA, ClimaApiService::class.java) }

    private fun <T> crearServicio(urlBase: String, servicio: Class<T>): T =
        Retrofit.Builder()
            .baseUrl(urlBase)
            .client(clienteHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(servicio)
}
