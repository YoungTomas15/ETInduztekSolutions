package duoc.induzteksolutions.viewmodels

import androidx.lifecycle.ViewModel
import duoc.induzteksolutions.repository.VisitaRepository
import duoc.induzteksolutions.repository.models.VisitaListado
import kotlinx.coroutines.flow.StateFlow

class VisitaListViewModel(visitaRepository: VisitaRepository) : ViewModel() {

    val visitas: StateFlow<List<VisitaListado>> = estadoDesde(visitaRepository.visitas, valorInicial = emptyList())
}
