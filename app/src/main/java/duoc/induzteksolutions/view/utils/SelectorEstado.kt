package duoc.induzteksolutions.view.utils

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import duoc.induzteksolutions.repository.models.EstadoEquipo
import duoc.induzteksolutions.view.theme.VerdeBueno
import duoc.induzteksolutions.view.theme.VerdeBuenoClaro

/** Selector Bueno / Malo con chips grandes (fáciles de tocar con guantes en terreno). */
@Composable
fun SelectorEstado(
    seleccionado: EstadoEquipo?,
    onSeleccion: (EstadoEquipo) -> Unit,
    error: String?,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            "Estado del equipo",
            style = MaterialTheme.typography.titleSmall,
            color = if (error != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            EstadoEquipo.entries.forEach { estado ->
                val (fondo, texto) = coloresEstado(estado)
                FilterChip(
                    selected = estado == seleccionado,
                    onClick = { onSeleccion(estado) },
                    label = { Text(estado.texto, style = MaterialTheme.typography.titleMedium) },
                    leadingIcon = { Icon(iconoEstado(estado), contentDescription = null) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = fondo,
                        selectedLabelColor = texto,
                        selectedLeadingIconColor = texto
                    ),
                    modifier = Modifier.weight(1f).height(56.dp)
                )
            }
        }
        AnimatedVisibility(visible = error != null) {
            Text(error ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
    }
}

/** Chip pequeño de solo lectura para mostrar el estado en listas y resúmenes. */
@Composable
fun EtiquetaEstado(estado: EstadoEquipo?) {
    if (estado == null) return
    val (fondo, texto) = coloresEstado(estado)
    AssistChip(
        onClick = {},
        label = { Text(estado.texto) },
        leadingIcon = { Icon(iconoEstado(estado), contentDescription = null) },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = fondo,
            labelColor = texto,
            leadingIconContentColor = texto
        )
    )
}

private fun iconoEstado(estado: EstadoEquipo) = when (estado) {
    EstadoEquipo.BUENO -> Icons.Default.CheckCircle
    EstadoEquipo.MALO -> Icons.Default.Cancel
}

// Verde para Bueno, rojo (color de error del tema) para Malo.
@Composable
private fun coloresEstado(estado: EstadoEquipo): Pair<Color, Color> = when (estado) {
    EstadoEquipo.BUENO -> VerdeBuenoClaro to VerdeBueno
    EstadoEquipo.MALO -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
}
