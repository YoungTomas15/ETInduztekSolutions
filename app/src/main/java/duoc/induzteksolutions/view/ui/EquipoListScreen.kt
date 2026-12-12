package duoc.induzteksolutions.view.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import duoc.induzteksolutions.repository.models.EquipoListado
import duoc.induzteksolutions.repository.models.buscarEstado
import duoc.induzteksolutions.repository.models.buscarTipo
import duoc.induzteksolutions.view.utils.EtiquetaEstado
import duoc.induzteksolutions.view.utils.MensajeCentrado
import duoc.induzteksolutions.viewmodels.EquipoListViewModel
import duoc.induzteksolutions.viewmodels.coincideCon

@Composable
fun EquipoListScreen(
    viewModel: EquipoListViewModel,
    onNuevoEquipo: () -> Unit,
    onVerHistorial: (equipoId: Long) -> Unit
) {
    val equipos by viewModel.equipos.collectAsStateWithLifecycle()
    var busqueda by rememberSaveable { mutableStateOf("") }
    val equiposEncontrados = equipos.filter { it.coincideCon(busqueda) }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it },
                label = { Text("Buscar equipo (código, tipo o cliente)") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            )
            if (equiposEncontrados.isEmpty()) {
                MensajeCentrado("No hay equipos que coincidan.")
            } else {
                GrillaDeEquipos(equiposEncontrados, onVerHistorial)
            }
        }
        FloatingActionButton(onClick = onNuevoEquipo, modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)) {
            Icon(Icons.Default.Add, contentDescription = "Nuevo equipo")
        }
    }
}

@Composable
private fun GrillaDeEquipos(equipos: List<EquipoListado>, onVerHistorial: (Long) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 320.dp),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(equipos, key = { it.id }) { equipo ->
            TarjetaEquipo(equipo = equipo, onClick = { onVerHistorial(equipo.id) })
        }
    }
}

@Composable
private fun TarjetaEquipo(equipo: EquipoListado, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    "${equipo.codigo} · ${buscarTipo(equipo.tipo)?.nombre ?: equipo.tipo}",
                    style = MaterialTheme.typography.titleMedium
                )
                Text("${equipo.marca} · ${equipo.modelo}", style = MaterialTheme.typography.bodySmall)
                Text("${equipo.cliente} · ${equipo.instalacion}", style = MaterialTheme.typography.bodySmall)
                Text(
                    if (equipo.cantidadRevisiones == 0) "Sin pruebas registradas"
                    else "${equipo.cantidadRevisiones} prueba(s) registrada(s)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            EtiquetaEstado(buscarEstado(equipo.ultimoEstado))
        }
    }
}
