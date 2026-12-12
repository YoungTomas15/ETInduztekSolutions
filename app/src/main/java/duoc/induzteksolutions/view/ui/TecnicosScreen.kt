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
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import duoc.induzteksolutions.repository.network.TecnicoRemoto
import duoc.induzteksolutions.view.utils.CampoTexto
import duoc.induzteksolutions.view.utils.ContenidoRemoto
import duoc.induzteksolutions.view.utils.DialogoConfirmacion
import duoc.induzteksolutions.view.utils.DialogoFormulario
import duoc.induzteksolutions.view.utils.MensajeInformativo
import duoc.induzteksolutions.viewmodels.TecnicoFormulario
import duoc.induzteksolutions.viewmodels.TecnicoViewModel

/** CRUD de técnicos contra el servidor. Sin servidor se muestra el motivo y un botón para reintentar. */
@Composable
fun TecnicosScreen(viewModel: TecnicoViewModel) {
    val tecnicos by viewModel.tecnicos.collectAsStateWithLifecycle()
    val formulario by viewModel.formulario.collectAsStateWithLifecycle()
    val mensaje by viewModel.mensaje.collectAsStateWithLifecycle()
    var tecnicoPorEliminar by remember { mutableStateOf<TecnicoRemoto?>(null) }

    ContenidoRemoto(estado = tecnicos, onReintentar = viewModel::cargarTecnicos) { listaDeTecnicos ->
        Box(Modifier.fillMaxSize()) {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item { MensajeInformativo(mensaje, onOcultar = viewModel::limpiarMensaje) }
                items(listaDeTecnicos, key = { it.id }) { tecnico ->
                    TarjetaTecnico(
                        tecnico = tecnico,
                        esUsuarioConectado = tecnico.id == viewModel.idTecnicoConectado,
                        onEditar = { viewModel.editarTecnico(tecnico) },
                        onEliminar = { tecnicoPorEliminar = tecnico }
                    )
                }
            }
            FloatingActionButton(
                onClick = viewModel::nuevoTecnico,
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
            ) {
                Icon(Icons.Default.PersonAdd, contentDescription = "Nuevo técnico")
            }
        }
    }

    formulario?.let { FormularioTecnico(it, viewModel) }
    tecnicoPorEliminar?.let { tecnico ->
        DialogoConfirmacion(
            titulo = "Eliminar técnico",
            texto = "¿Eliminar a ${tecnico.nombre} del servidor?",
            textoConfirmar = "Eliminar",
            onConfirmar = {
                tecnicoPorEliminar = null
                viewModel.eliminarTecnico(tecnico)
            },
            onCancelar = { tecnicoPorEliminar = null }
        )
    }
}

@Composable
private fun TarjetaTecnico(
    tecnico: TecnicoRemoto,
    esUsuarioConectado: Boolean,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Engineering, contentDescription = null)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(tecnico.nombre, style = MaterialTheme.typography.titleMedium)
                Text(tecnico.email, style = MaterialTheme.typography.bodySmall)
                if (esUsuarioConectado) {
                    Text("Sesión iniciada", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
            }
            IconButton(onClick = onEditar) { Icon(Icons.Default.Edit, contentDescription = "Editar ${tecnico.nombre}") }
            if (!esUsuarioConectado) {
                IconButton(onClick = onEliminar) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar ${tecnico.nombre}", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun FormularioTecnico(formulario: TecnicoFormulario, viewModel: TecnicoViewModel) {
    DialogoFormulario(
        titulo = if (formulario.esEdicion) "Editar técnico" else "Nuevo técnico",
        guardando = formulario.guardando,
        mensajeError = formulario.mensajeError,
        onGuardar = viewModel::guardarTecnico,
        onCancelar = viewModel::cerrarFormulario
    ) {
        CampoTexto(
            valor = formulario.nombre,
            onValorCambia = viewModel::onNombreCambia,
            etiqueta = "Nombre",
            icono = Icons.Default.Person,
            error = formulario.errorNombre
        )
        CampoTexto(
            valor = formulario.email,
            onValorCambia = viewModel::onEmailCambia,
            etiqueta = "Email",
            icono = Icons.Default.Email,
            error = formulario.errorEmail,
            tipoTeclado = KeyboardType.Email
        )
        CampoTexto(
            valor = formulario.clave,
            onValorCambia = viewModel::onClaveCambia,
            etiqueta = if (formulario.esEdicion) "Nueva contraseña (opcional)" else "Contraseña",
            icono = Icons.Default.Lock,
            error = formulario.errorClave,
            ayuda = if (formulario.esEdicion) "Déjala vacía para mantener la actual" else null,
            tipoTeclado = KeyboardType.Password
        )
    }
}
