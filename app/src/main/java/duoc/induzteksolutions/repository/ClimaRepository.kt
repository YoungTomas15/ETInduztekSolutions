package duoc.induzteksolutions.repository

import duoc.induzteksolutions.repository.models.Instalacion
import duoc.induzteksolutions.repository.network.ClimaApiService
import duoc.induzteksolutions.repository.network.ClimaRespuesta
import duoc.induzteksolutions.repository.network.ResultadoApi
import duoc.induzteksolutions.repository.network.llamarApi

class ClimaRepository(private val climaApi: ClimaApiService) {

    suspend fun obtenerClimaActual(instalacion: Instalacion): ResultadoApi<ClimaRespuesta> =
        llamarApi { climaApi.climaActual(instalacion.latitud, instalacion.longitud) }
}
