package duoc.induzteksolutions.view.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import duoc.induzteksolutions.repository.models.Equipo
import duoc.induzteksolutions.repository.models.buscarEstado
import duoc.induzteksolutions.repository.models.buscarTipo
import duoc.induzteksolutions.repository.models.nombreParametro
import duoc.induzteksolutions.view.utils.DialogoConfirmacion
import duoc.induzteksolutions.view.utils.EtiquetaEstado
import duoc.induzteksolutions.view.utils.MensajeCentrado
import duoc.induzteksolutions.view.utils.MensajeInformativo
import duoc.induzteksolutions.view.utils.PantallaCargando
import duoc.induzteksolutions.view.utils.formatearFecha
import duoc.induzteksolutions.view.utils.formatearNumero
import duoc.induzteksolutions.view.utils.formatearVariacion
import duoc.induzteksolutions.viewmodels.HistorialEquipoViewModel
import duoc.induzteksolutions.viewmodels.MedicionComparada
import duoc.induzteksolutions.viewmodels.RevisionConMediciones

/** Todas las pruebas de un equipo, de la más nueva a la más antigua, comparadas con la prueba anterior. */
@Composable
fun HistorialEquipoScreen(
    viewModel: HistorialEquipoViewModel,
    onEditarEquipo: (equipoId: Long) -> Unit,
    onEquipoEliminado: () -> Unit
) {
    val historial by viewModel.historial.collectAsStateWithLifecycle()
    val mensaje by viewModel.mensaje.collectAsStateWithLifecycle()
    val equipoEliminado by viewModel.equipoEliminado.collectAsStateWithLifecycle()
    var confirmarEliminar by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(equipoEliminado) {
        if (equipoEliminado) onEquipoEliminado()
    }

    val equipo = historial.equipo
    when {
        historial.cargando -> PantallaCargando()
        equipo == null -> MensajeCentrado("Este equipo ya no existe.")
        else -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                TarjetaDatosEquipo(
                    equipo = equipo,
                    cantidadPruebas = historial.revisiones.size,
                    onEditar = { onEditarEquipo(equipo.id) },
                    onEliminar = { confirmarEliminar = true }
                )
            }
            item { MensajeInformativo(mensaje, onOcultar = viewModel::limpiarMensaje) }
            if (historial.revisiones.isEmpty()) {
                item { Text("Este equipo aún no tiene pruebas registradas.") }
            }
            items(historial.revisiones, key = { it.revision.id }) { revision -> TarjetaPrueba(revision) }
        }
    }

    if (confirmarEliminar && equipo != null) {
        DialogoConfirmacion(
            titulo = "Eliminar equipo",
            texto = "¿Eliminar ${equipo.codigo}? Solo se puede si no tiene pruebas registradas.",
            textoConfirmar = "Eliminar",
            onConfirmar = {
                confirmarEliminar = false
                viewModel.eliminarEquipo()
            },
            onCancelar = { confirmarEliminar = false }
        )
    }
}

@Composable
private fun TarjetaDatosEquipo(equipo: Equipo, cantidadPruebas: Int, onEditar: () -> Unit, onEliminar: () -> Unit) {
    ElevatedCard(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text(equipo.codigo, style = MaterialTheme.typography.headlineSmall)
                Text("${buscarTipo(equipo.tipo)?.nombre ?: equipo.tipo} · ${equipo.marca} · ${equipo.modelo}")
                Text(
                    "$cantidadPruebas prueba(s) registrada(s)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onEditar) { Icon(Icons.Default.Edit, contentDescription = "Editar equipo") }
            IconButton(onClick = onEliminar) {
                Icon(Icons.Default.Delete, contentDescription = "Eliminar equipo", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun TarjetaPrueba(prueba: RevisionConMediciones) {
    val revision = prueba.revision
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(formatearFecha(revision.fechaHora), style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Visita N° ${revision.visitaId} · ${revision.tecnico}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                EtiquetaEstado(buscarEstado(revision.estado))
            }
            revision.justificacion?.let { Text("Motivo: $it", color = MaterialTheme.colorScheme.error) }
            if (prueba.mediciones.isNotEmpty()) {
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                prueba.mediciones.forEach { FilaMedicionComparada(it) }
            }
            revision.fotoUri?.let { uri ->
                Spacer(Modifier.height(8.dp))
                AsyncImage(
                    model = uri,
                    contentDescription = "Evidencia",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(96.dp).clip(RoundedCornerShape(8.dp))
                )
            }
        }
    }
}

// Ejemplo: "Resistencia de aislamiento: 1150 MΩ  (antes 1200, -4,2 %)"
@Composable
private fun FilaMedicionComparada(comparada: MedicionComparada) {
    val medicion = comparada.medicion
    Row(Modifier.padding(vertical = 2.dp)) {
        Text("${nombreParametro(medicion.parametro)}: ", fontWeight = FontWeight.SemiBold)
        Text("${formatearNumero(medicion.valor)} ${medicion.unidad}")
        comparada.anterior?.let { valorAnterior ->
            val variacion = comparada.variacionPorcentual?.let { ", ${formatearVariacion(it)}" }.orEmpty()
            Text("  (antes ${formatearNumero(valorAnterior)}$variacion)", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
