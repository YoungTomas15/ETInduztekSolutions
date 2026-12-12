package duoc.induzteksolutions.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import duoc.induzteksolutions.navegations.Rutas
import duoc.induzteksolutions.repository.EquipoRepository
import duoc.induzteksolutions.repository.ResultadoOperacion
import duoc.induzteksolutions.repository.models.Equipo
import duoc.induzteksolutions.repository.models.Medicion
import duoc.induzteksolutions.repository.models.RevisionHistorial
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class MedicionComparada(
    val medicion: Medicion,
    val anterior: Double?,
    val variacionPorcentual: Double?
)

data class RevisionConMediciones(
    val revision: RevisionHistorial,
    val mediciones: List<MedicionComparada>
)

data class HistorialEstado(
    val cargando: Boolean = true,
    val equipo: Equipo? = null,
    val revisiones: List<RevisionConMediciones> = emptyList()
)

class HistorialEquipoViewModel(
    estadoGuardado: SavedStateHandle,
    private val equipoRepository: EquipoRepository
) : ViewModel() {

    private val equipoId: Long = checkNotNull(estadoGuardado[Rutas.ARG_EQUIPO_ID])

    val historial: StateFlow<HistorialEstado> = estadoDesde(
        combine(
            equipoRepository.observarEquipo(equipoId),
            equipoRepository.observarHistorial(equipoId),
            equipoRepository.observarMediciones(equipoId)
        ) { equipo, revisiones, mediciones ->
            HistorialEstado(cargando = false, equipo = equipo, revisiones = compararConLaPruebaAnterior(revisiones, mediciones))
        },
        valorInicial = HistorialEstado()
    )

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    private val _equipoEliminado = MutableStateFlow(false)
    val equipoEliminado: StateFlow<Boolean> = _equipoEliminado.asStateFlow()

    fun limpiarMensaje() {
        _mensaje.value = null
    }

    fun eliminarEquipo() {
        val equipo = historial.value.equipo ?: return
        viewModelScope.launch {
            when (val resultado = equipoRepository.eliminarEquipo(equipo)) {
                is ResultadoOperacion.Exito -> _equipoEliminado.value = true
                is ResultadoOperacion.Error -> _mensaje.value = resultado.mensaje
            }
        }
    }
}

/** Las revisiones vienen de la más nueva a la más antigua, así que la "anterior" es la siguiente de la lista. */
fun compararConLaPruebaAnterior(
    revisiones: List<RevisionHistorial>,
    mediciones: List<Medicion>
): List<RevisionConMediciones> =
    revisiones.mapIndexed { posicion, revision ->
        val medicionesPrevias = mediciones.filter { it.revisionId == revisiones.getOrNull(posicion + 1)?.id }
        RevisionConMediciones(
            revision = revision,
            mediciones = mediciones.filter { it.revisionId == revision.id }.map { medicion ->
                val valorAnterior = medicionesPrevias.find { it.parametro == medicion.parametro }?.valor
                MedicionComparada(
                    medicion = medicion,
                    anterior = valorAnterior,
                    variacionPorcentual = Validaciones.variacionPorcentual(medicion.valor, valorAnterior)
                )
            }
        )
    }
