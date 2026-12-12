package duoc.induzteksolutions.view.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import duoc.induzteksolutions.repository.models.buscarEstado
import duoc.induzteksolutions.repository.network.RevisionRemota
import duoc.induzteksolutions.repository.network.VisitaRemota
import duoc.induzteksolutions.view.utils.ContenidoRemoto
import duoc.induzteksolutions.view.utils.EtiquetaEstado
import duoc.induzteksolutions.view.utils.MensajeCentrado
import duoc.induzteksolutions.view.utils.formatearFecha
import duoc.induzteksolutions.viewmodels.ProtocolosServidorViewModel

/** Lo que quedó guardado en MySQL después de sincronizar. Es de solo lectura. */
@Composable
fun ProtocolosServidorScreen(viewModel: ProtocolosServidorViewModel) {
    val protocolos by viewModel.protocolos.collectAsStateWithLifecycle()

    ContenidoRemoto(estado = protocolos, onReintentar = viewModel::cargarProtocolos) { listaDeProtocolos ->
        if (listaDeProtocolos.isEmpty()) {
            MensajeCentrado("El servidor todavía no tiene protocolos.\nFinaliza una visita y sincronízala.")
        } else {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item { EncabezadoProtocolos(cantidad = listaDeProtocolos.size, onRecargar = viewModel::cargarProtocolos) }
                items(listaDeProtocolos, key = { it.id ?: it.idLocal }) { protocolo -> TarjetaProtocoloRemoto(protocolo) }
            }
        }
    }
}

@Composable
private fun EncabezadoProtocolos(cantidad: Int, onRecargar: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("$cantidad protocolo(s) en el servidor", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        IconButton(onClick = onRecargar) { Icon(Icons.Default.Refresh, contentDescription = "Recargar") }
    }
}

@Composable
private fun TarjetaProtocoloRemoto(protocolo: VisitaRemota) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("Registro N° ${protocolo.id} · Protocolo local N° ${protocolo.idLocal}", style = MaterialTheme.typography.titleMedium)
            Text("${protocolo.cliente} · ${protocolo.instalacion}")
            Text(
                "${formatearFecha(protocolo.fechaHora)} · ${protocolo.tecnico}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (protocolo.observaciones.isNotBlank()) {
                Text("Observaciones: ${protocolo.observaciones}", style = MaterialTheme.typography.bodySmall)
            }
            if (protocolo.revisiones.isNotEmpty()) {
                HorizontalDivider(Modifier.padding(vertical = 6.dp))
                protocolo.revisiones.forEach { revision -> FilaRevisionRemota(revision) }
            }
        }
    }
}

@Composable
private fun FilaRevisionRemota(revision: RevisionRemota) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(revision.codigoEquipo)
            if (revision.mediciones.isNotBlank()) {
                Text(revision.mediciones, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        EtiquetaEstado(buscarEstado(revision.estado))
    }
}
