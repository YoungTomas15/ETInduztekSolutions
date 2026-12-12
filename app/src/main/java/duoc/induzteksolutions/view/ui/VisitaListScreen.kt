package duoc.induzteksolutions.view.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import duoc.induzteksolutions.repository.models.VisitaListado
import duoc.induzteksolutions.view.utils.MensajeCentrado
import duoc.induzteksolutions.view.utils.formatearFecha
import duoc.induzteksolutions.viewmodels.VisitaListViewModel

@Composable
fun VisitaListScreen(
    viewModel: VisitaListViewModel,
    onNuevaVisita: () -> Unit,
    onAbrirVisita: (Long) -> Unit
) {
    val visitas by viewModel.visitas.collectAsStateWithLifecycle()

    Box(Modifier.fillMaxSize()) {
        if (visitas.isEmpty()) {
            MensajeCentrado("No hay visitas registradas.\nPresiona + para crear una.")
        } else {
            GrillaDeVisitas(visitas, onAbrirVisita)
        }
        FloatingActionButton(onClick = onNuevaVisita, modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)) {
            Icon(Icons.Default.Add, contentDescription = "Nueva visita")
        }
    }
}

// Grilla adaptable: 1 columna en celular vertical y 2 o más en tablet u horizontal.
@Composable
private fun GrillaDeVisitas(visitas: List<VisitaListado>, onAbrirVisita: (Long) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 320.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(visitas, key = { it.id }) { visita ->
            TarjetaVisita(visita = visita, onClick = { onAbrirVisita(visita.id) })
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TarjetaVisita(visita: VisitaListado, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(visita.cliente, style = MaterialTheme.typography.titleMedium)
            Text(visita.instalacion)
            Text(
                "${formatearFecha(visita.fechaHora)} · ${visita.tecnico}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EtiquetaAvance(visita.finalizada, onClick)
                AssistChip(onClick = onClick, label = { Text("${visita.cantidadEquipos} equipos") })
                if (visita.cantidadMalos > 0) {
                    AssistChip(
                        onClick = onClick,
                        label = { Text("${visita.cantidadMalos} malo(s)", color = MaterialTheme.colorScheme.error) }
                    )
                }
                if (visita.finalizada) EtiquetaSincronizacion(visita.sincronizado, onClick)
            }
        }
    }
}

@Composable
private fun EtiquetaAvance(finalizada: Boolean, onClick: () -> Unit) {
    AssistChip(
        onClick = onClick,
        label = { Text(if (finalizada) "Finalizada" else "En curso") },
        leadingIcon = { Icon(if (finalizada) Icons.Default.Lock else Icons.Default.Edit, contentDescription = null) }
    )
}

@Composable
private fun EtiquetaSincronizacion(sincronizada: Boolean, onClick: () -> Unit) {
    AssistChip(
        onClick = onClick,
        label = { Text(if (sincronizada) "En servidor" else "Pendiente de envío") },
        leadingIcon = {
            Icon(if (sincronizada) Icons.Default.CloudDone else Icons.Default.CloudUpload, contentDescription = null)
        }
    )
}
