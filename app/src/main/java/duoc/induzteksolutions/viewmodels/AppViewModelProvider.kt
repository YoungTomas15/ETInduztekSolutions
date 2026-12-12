package duoc.induzteksolutions.viewmodels

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import duoc.induzteksolutions.ContenedorDependencias
import duoc.induzteksolutions.InduztekApplication

/** Le dice a Android cómo crear cada ViewModel con los repositorios que necesita. */
object AppViewModelProvider {

    val Factory = viewModelFactory {
        initializer { LoginViewModel(dependencias().tecnicoRepository) }
        initializer { VisitaListViewModel(dependencias().visitaRepository) }
        initializer {
            VisitaFormViewModel(
                createSavedStateHandle(),
                dependencias().visitaRepository,
                dependencias().clienteRepository,
                dependencias().tecnicoRepository
            )
        }
        initializer {
            ResumenViewModel(
                createSavedStateHandle(),
                dependencias().visitaRepository,
                dependencias().climaRepository,
                dependencias().notificador
            )
        }
        initializer {
            RevisionFormViewModel(createSavedStateHandle(), dependencias().visitaRepository, dependencias().equipoRepository)
        }
        initializer { EquipoListViewModel(dependencias().equipoRepository) }
        initializer {
            EquipoFormViewModel(createSavedStateHandle(), dependencias().equipoRepository, dependencias().clienteRepository)
        }
        initializer { HistorialEquipoViewModel(createSavedStateHandle(), dependencias().equipoRepository) }
        initializer { ClienteViewModel(dependencias().clienteRepository) }
        initializer { TecnicoViewModel(dependencias().tecnicoRepository) }
        initializer { ProtocolosServidorViewModel(dependencias().visitaRepository) }
    }
}

private fun CreationExtras.dependencias(): ContenedorDependencias =
    (this[APPLICATION_KEY] as InduztekApplication).dependencias
