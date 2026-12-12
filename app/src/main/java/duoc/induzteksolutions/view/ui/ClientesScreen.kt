package duoc.induzteksolutions.view.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import duoc.induzteksolutions.repository.models.Cliente
import duoc.induzteksolutions.repository.models.ClienteConInstalaciones
import duoc.induzteksolutions.repository.models.Instalacion
import duoc.induzteksolutions.view.utils.CampoTexto
import duoc.induzteksolutions.view.utils.DialogoConfirmacion
import duoc.induzteksolutions.view.utils.DialogoFormulario
import duoc.induzteksolutions.view.utils.MensajeCentrado
import duoc.induzteksolutions.view.utils.MensajeInformativo
import duoc.induzteksolutions.viewmodels.ClienteFormulario
import duoc.induzteksolutions.viewmodels.ClienteViewModel
import duoc.induzteksolutions.viewmodels.InstalacionFormulario

/** Qué se va a eliminar: se confirma antes de borrar. */
private sealed interface Eliminacion {
    data class DeCliente(val cliente: Cliente) : Eliminacion
    data class DeInstalacion(val instalacion: Instalacion) : Eliminacion
}

@Composable
fun ClientesScreen(viewModel: ClienteViewModel) {
    val clientes by viewModel.clientes.collectAsStateWithLifecycle()
    val clienteEnEdicion by viewModel.clienteEnEdicion.collectAsStateWithLifecycle()
    val instalacionEnEdicion by viewModel.instalacionEnEdicion.collectAsStateWithLifecycle()
    val mensaje by viewModel.mensaje.collectAsStateWithLifecycle()
    var eliminacionPendiente by remember { mutableStateOf<Eliminacion?>(null) }

    Box(Modifier.fillMaxSize()) {
        if (clientes.isEmpty()) {
            MensajeCentrado("No hay clientes registrados.\nPresiona + para crear uno.")
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item { MensajeInformativo(mensaje, onOcultar = viewModel::limpiarMensaje) }
                items(clientes, key = { it.cliente.id }) { clienteConInstalaciones ->
                    TarjetaCliente(
                        datos = clienteConInstalaciones,
                        onEditarCliente = viewModel::editarCliente,
                        onEliminarCliente = { eliminacionPendiente = Eliminacion.DeCliente(it) },
                        onNuevaInstalacion = viewModel::nuevaInstalacion,
                        onEditarInstalacion = viewModel::editarInstalacion,
                        onEliminarInstalacion = { eliminacionPendiente = Eliminacion.DeInstalacion(it) }
                    )
                }
            }
        }
        FloatingActionButton(onClick = viewModel::nuevoCliente, modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)) {
            Icon(Icons.Default.Add, contentDescription = "Nuevo cliente")
        }
    }

    clienteEnEdicion?.let { formulario -> FormularioCliente(formulario, viewModel) }
    instalacionEnEdicion?.let { formulario -> FormularioInstalacion(formulario, viewModel) }
    eliminacionPendiente?.let { eliminacion ->
        ConfirmarEliminacion(
            eliminacion = eliminacion,
            onConfirmar = {
                when (eliminacion) {
                    is Eliminacion.DeCliente -> viewModel.eliminarCliente(eliminacion.cliente)
                    is Eliminacion.DeInstalacion -> viewModel.eliminarInstalacion(eliminacion.instalacion)
                }
                eliminacionPendiente = null
            },
            onCancelar = { eliminacionPendiente = null }
        )
    }
}

@Composable
private fun TarjetaCliente(
    datos: ClienteConInstalaciones,
    onEditarCliente: (Cliente) -> Unit,
    onEliminarCliente: (Cliente) -> Unit,
    onNuevaInstalacion: (clienteId: Long) -> Unit,
    onEditarInstalacion: (Instalacion) -> Unit,
    onEliminarInstalacion: (Instalacion) -> Unit
) {
    val cliente = datos.cliente
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Business, contentDescription = null)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(cliente.nombre, style = MaterialTheme.typography.titleMedium)
                    Text("RUT ${cliente.rut}", style = MaterialTheme.typography.bodySmall)
                }
                IconButton(onClick = { onEditarCliente(cliente) }) {
                    Icon(Icons.Default.Edit, contentDescription = "Editar ${cliente.nombre}")
                }
                IconButton(onClick = { onEliminarCliente(cliente) }) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar ${cliente.nombre}", tint = MaterialTheme.colorScheme.error)
                }
            }
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            if (datos.instalaciones.isEmpty()) {
                Text("Sin instalaciones", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            datos.instalaciones.forEach { instalacion ->
                FilaInstalacion(
                    instalacion = instalacion,
                    onEditar = { onEditarInstalacion(instalacion) },
                    onEliminar = { onEliminarInstalacion(instalacion) }
                )
            }
            TextButton(onClick = { onNuevaInstalacion(cliente.id) }) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Agregar instalación")
            }
        }
    }
}

@Composable
private fun FilaInstalacion(instalacion: Instalacion, onEditar: () -> Unit, onEliminar: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Factory, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(instalacion.nombre)
            Text(instalacion.direccion, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        IconButton(onClick = onEditar) { Icon(Icons.Default.Edit, contentDescription = "Editar ${instalacion.nombre}") }
        IconButton(onClick = onEliminar) {
            Icon(Icons.Default.Delete, contentDescription = "Eliminar ${instalacion.nombre}", tint = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun FormularioCliente(formulario: ClienteFormulario, viewModel: ClienteViewModel) {
    DialogoFormulario(
        titulo = if (formulario.esEdicion) "Editar cliente" else "Nuevo cliente",
        guardando = false,
        onGuardar = viewModel::guardarCliente,
        onCancelar = viewModel::cerrarFormularioCliente
    ) {
        CampoTexto(
            valor = formulario.nombre,
            onValorCambia = viewModel::onNombreClienteCambia,
            etiqueta = "Nombre o razón social",
            icono = Icons.Default.Business,
            error = formulario.errorNombre
        )
        CampoTexto(
            valor = formulario.rut,
            onValorCambia = viewModel::onRutCambia,
            etiqueta = "RUT",
            icono = Icons.Default.Badge,
            error = formulario.errorRut,
            ayuda = "Ejemplo: 76.111.111-6"
        )
    }
}

@Composable
private fun FormularioInstalacion(formulario: InstalacionFormulario, viewModel: ClienteViewModel) {
    DialogoFormulario(
        titulo = if (formulario.esEdicion) "Editar instalación" else "Nueva instalación",
        guardando = false,
        onGuardar = viewModel::guardarInstalacion,
        onCancelar = viewModel::cerrarFormularioInstalacion
    ) {
        CampoTexto(
            valor = formulario.nombre,
            onValorCambia = viewModel::onNombreInstalacionCambia,
            etiqueta = "Nombre",
            icono = Icons.Default.Factory,
            error = formulario.errorNombre
        )
        CampoTexto(
            valor = formulario.direccion,
            onValorCambia = viewModel::onDireccionCambia,
            etiqueta = "Dirección",
            icono = Icons.Default.Place,
            error = formulario.errorDireccion
        )
        CampoTexto(
            valor = formulario.latitud,
            onValorCambia = viewModel::onLatitudCambia,
            etiqueta = "Latitud",
            icono = Icons.Default.MyLocation,
            error = formulario.errorLatitud,
            ayuda = "Se usa para consultar el clima. Ej: -33,45",
            tipoTeclado = KeyboardType.Text
        )
        CampoTexto(
            valor = formulario.longitud,
            onValorCambia = viewModel::onLongitudCambia,
            etiqueta = "Longitud",
            icono = Icons.Default.MyLocation,
            error = formulario.errorLongitud,
            ayuda = "Ej: -70,66",
            tipoTeclado = KeyboardType.Text
        )
    }
}

@Composable
private fun ConfirmarEliminacion(eliminacion: Eliminacion, onConfirmar: () -> Unit, onCancelar: () -> Unit) {
    val (titulo, texto) = when (eliminacion) {
        is Eliminacion.DeCliente ->
            "Eliminar cliente" to "¿Eliminar ${eliminacion.cliente.nombre}? Solo se puede si no tiene instalaciones."
        is Eliminacion.DeInstalacion ->
            "Eliminar instalación" to "¿Eliminar ${eliminacion.instalacion.nombre}? Solo se puede si no tiene equipos ni visitas."
    }
    DialogoConfirmacion(
        titulo = titulo,
        texto = texto,
        textoConfirmar = "Eliminar",
        onConfirmar = onConfirmar,
        onCancelar = onCancelar
    )
}
