package duoc.induzteksolutions.viewmodels

import androidx.lifecycle.ViewModel
import duoc.induzteksolutions.repository.EquipoRepository
import duoc.induzteksolutions.repository.models.EquipoListado
import duoc.induzteksolutions.repository.models.buscarTipo
import kotlinx.coroutines.flow.StateFlow

class EquipoListViewModel(equipoRepository: EquipoRepository) : ViewModel() {

    val equipos: StateFlow<List<EquipoListado>> = estadoDesde(equipoRepository.equipos, valorInicial = emptyList())
}

fun EquipoListado.coincideCon(busqueda: String): Boolean {
    val texto = busqueda.trim()
    val nombreDelTipo = buscarTipo(tipo)?.nombre ?: tipo
    return texto.isEmpty() || listOf(codigo, nombreDelTipo, cliente, instalacion).any { it.contains(texto, ignoreCase = true) }
}
