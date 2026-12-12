package duoc.induzteksolutions.view.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddTask
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import duoc.induzteksolutions.navegations.Rutas
import duoc.induzteksolutions.navegations.opcionesMenu

@Composable
fun InicioScreen(
    nombreTecnico: String,
    conectadoAlServidor: Boolean,
    onNuevaVisita: () -> Unit,
    onNavegar: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Hola, $nombreTecnico", style = MaterialTheme.typography.headlineMedium)
        Text(
            if (conectadoAlServidor) "Conectado al servidor" else "Modo sin conexión: los datos quedan en el teléfono",
            style = MaterialTheme.typography.bodySmall,
            color = if (conectadoAlServidor) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text("¿Qué deseas hacer?", style = MaterialTheme.typography.bodyLarge)

        TarjetaAcceso(texto = "Nueva visita", icono = Icons.Default.AddTask, destacada = true, onClick = onNuevaVisita)
        opcionesMenu.filter { it.ruta != Rutas.INICIO }.forEach { opcion ->
            TarjetaAcceso(texto = opcion.texto, icono = opcion.icono, onClick = { onNavegar(opcion.ruta) })
        }
    }
}

@Composable
private fun TarjetaAcceso(texto: String, icono: ImageVector, onClick: () -> Unit, destacada: Boolean = false) {
    val colores = if (destacada) CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    else CardDefaults.cardColors()
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth(), colors = colores) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icono, contentDescription = null, modifier = Modifier.size(32.dp))
            Spacer(Modifier.width(16.dp))
            Text(texto, style = MaterialTheme.typography.titleMedium)
        }
    }
}
