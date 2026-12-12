package duoc.induzteksolutions.view.utils

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import duoc.induzteksolutions.viewmodels.EstadoRemoto
import kotlinx.coroutines.delay

@Composable
fun BotonConCarga(
    texto: String,
    cargando: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icono: ImageVector? = null,
    textoMientrasCarga: String = texto
) {
    Button(onClick = onClick, enabled = !cargando, modifier = modifier.fillMaxWidth().height(50.dp)) {
        if (cargando) {
            CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
            Spacer(Modifier.width(8.dp))
        } else if (icono != null) {
            Icon(icono, contentDescription = null)
            Spacer(Modifier.width(8.dp))
        }
        Text(if (cargando) textoMientrasCarga else texto)
    }
}

@Composable
fun DialogoConfirmacion(
    titulo: String,
    texto: String,
    textoConfirmar: String,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit,
    icono: ImageVector? = null
) {
    AlertDialog(
        onDismissRequest = onCancelar,
        icon = icono?.let { { Icon(it, contentDescription = null) } },
        title = { Text(titulo) },
        text = { Text(texto) },
        confirmButton = { TextButton(onClick = onConfirmar) { Text(textoConfirmar) } },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    )
}

/** Formulario corto dentro de un diálogo (cliente, instalación, técnico). */
@Composable
fun DialogoFormulario(
    titulo: String,
    guardando: Boolean,
    onGuardar: () -> Unit,
    onCancelar: () -> Unit,
    mensajeError: String? = null,
    campos: @Composable () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(titulo) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                campos()
                mensajeError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(onClick = onGuardar, enabled = !guardando) { Text(if (guardando) "Guardando..." else "Guardar") }
        },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    )
}

@Composable
fun PantallaCargando() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
}

@Composable
fun MensajeCentrado(texto: String, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        Text(texto, textAlign = TextAlign.Center)
    }
}

@Composable
fun MensajeInformativo(mensaje: String?, onOcultar: () -> Unit) {
    LaunchedEffect(mensaje) {
        if (mensaje != null) {
            delay(DURACION_MENSAJE_MS)
            onOcultar()
        }
    }
    mensaje?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
}

private const val DURACION_MENSAJE_MS = 4_000L

@Composable
fun FilaDato(etiqueta: String, valor: String) {
    Row(Modifier.padding(vertical = 2.dp)) {
        Text("$etiqueta: ", fontWeight = FontWeight.SemiBold)
        Text(valor)
    }
}

/** Muestra lo que corresponda a un dato de internet: cargando, sin servidor (con reintentar) o el contenido. */
@Composable
fun <T> ContenidoRemoto(
    estado: EstadoRemoto<T>,
    onReintentar: () -> Unit,
    contenido: @Composable (T) -> Unit
) {
    when (estado) {
        EstadoRemoto.Cargando -> PantallaCargando()
        is EstadoRemoto.NoDisponible -> ServidorNoDisponible(estado.motivo, onReintentar)
        is EstadoRemoto.Disponible -> contenido(estado.datos)
    }
}

@Composable
private fun ServidorNoDisponible(motivo: String, onReintentar: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.CloudOff, contentDescription = null, modifier = Modifier.size(48.dp))
        Spacer(Modifier.height(12.dp))
        Text(motivo, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Text(
            "Esta sección necesita el servidor encendido.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        OutlinedButton(onClick = onReintentar) {
            Icon(Icons.Default.Refresh, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Reintentar")
        }
    }
}
