package duoc.induzteksolutions.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import duoc.induzteksolutions.repository.network.ResultadoApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

// Al girar el teléfono la pantalla deja de observar por un instante; 5 s evitan repetir la consulta.
private const val MANTENER_CONSULTA_SIN_OBSERVADORES_MS = 5_000L

fun <T> ViewModel.estadoDesde(flujo: Flow<T>, valorInicial: T): StateFlow<T> =
    flujo.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(MANTENER_CONSULTA_SIN_OBSERVADORES_MS),
        valorInicial
    )

/** Estado de un dato que viene de internet, tal como lo necesita la pantalla. */
sealed interface EstadoRemoto<out T> {
    data object Cargando : EstadoRemoto<Nothing>
    data class Disponible<T>(val datos: T) : EstadoRemoto<T>
    data class NoDisponible(val motivo: String) : EstadoRemoto<Nothing>
}

fun <T> ResultadoApi<T>.comoEstadoRemoto(): EstadoRemoto<T> = when (this) {
    is ResultadoApi.Exito -> EstadoRemoto.Disponible(datos)
    is ResultadoApi.ErrorServidor, ResultadoApi.SinConexion -> EstadoRemoto.NoDisponible(mensaje)
}
