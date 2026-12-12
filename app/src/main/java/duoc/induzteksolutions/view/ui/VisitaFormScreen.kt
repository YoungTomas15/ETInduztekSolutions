package duoc.induzteksolutions.view.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import duoc.induzteksolutions.repository.models.Cliente
import duoc.induzteksolutions.view.utils.AnimacionEntradaFormulario
import duoc.induzteksolutions.view.utils.BotonConCarga
import duoc.induzteksolutions.view.utils.CampoTexto
import duoc.induzteksolutions.view.utils.PantallaCargando
import duoc.induzteksolutions.view.utils.SelectorLista
import duoc.induzteksolutions.view.utils.esPantallaAncha
import duoc.induzteksolutions.view.utils.formatearFecha
import duoc.induzteksolutions.view.utils.sacudirAlFallar
import duoc.induzteksolutions.viewmodels.Validaciones
import duoc.induzteksolutions.viewmodels.VisitaFormEstado
import duoc.induzteksolutions.viewmodels.VisitaFormViewModel

/** Crea una visita nueva o edita una existente (según venga o no el id en la ruta). */
@Composable
fun VisitaFormScreen(
    viewModel: VisitaFormViewModel,
    onGuardada: (visitaId: Long) -> Unit,
    onCancelar: () -> Unit
) {
    val formulario by viewModel.estado.collectAsStateWithLifecycle()
    val clientes by viewModel.clientes.collectAsStateWithLifecycle()

    LaunchedEffect(formulario.visitaGuardadaId) {
        formulario.visitaGuardadaId?.let(onGuardada)
    }

    if (formulario.cargando) {
        PantallaCargando()
        return
    }

    AnimacionEntradaFormulario {
        val modificador = Modifier
            .fillMaxSize()
            .sacudirAlFallar(formulario.intentosFallidos)
            .padding(16.dp)

        if (esPantallaAncha()) {
            Row(modificador, horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    SeccionResponsableYLugar(formulario, clientes, viewModel)
                }
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    SeccionObservacionesYBotones(formulario, viewModel, onCancelar)
                }
            }
        } else {
            Column(modificador.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                SeccionResponsableYLugar(formulario, clientes, viewModel)
                SeccionObservacionesYBotones(formulario, viewModel, onCancelar)
            }
        }
    }
}

@Composable
private fun SeccionResponsableYLugar(
    formulario: VisitaFormEstado,
    clientes: List<Cliente>,
    viewModel: VisitaFormViewModel
) {
    val instalacionElegida = formulario.instalaciones.find { it.id == formulario.instalacionId }
    val puedeCambiarLugar = !formulario.lugarBloqueado

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedCard(Modifier.fillMaxWidth()) {
            ListItem(
                headlineContent = { Text(formulario.tecnico) },
                supportingContent = { Text("Técnico responsable") },
                leadingContent = { Icon(Icons.Default.Person, contentDescription = null) }
            )
            ListItem(
                headlineContent = { Text(formatearFecha(formulario.fechaHora)) },
                supportingContent = { Text("Fecha y hora de la visita") },
                leadingContent = { Icon(Icons.Default.Event, contentDescription = null) }
            )
        }
        SelectorLista(
            etiqueta = "Cliente",
            icono = Icons.Default.Business,
            opciones = clientes,
            seleccionada = clientes.find { it.id == formulario.clienteId },
            textoOpcion = { it.nombre },
            onSeleccion = { viewModel.onClienteCambia(it.id) },
            error = formulario.errores.cliente,
            habilitado = puedeCambiarLugar
        )
        SelectorLista(
            etiqueta = "Instalación",
            icono = Icons.Default.Factory,
            opciones = formulario.instalaciones,
            seleccionada = instalacionElegida,
            textoOpcion = { it.nombre },
            onSeleccion = { viewModel.onInstalacionCambia(it.id) },
            error = formulario.errores.instalacion,
            habilitado = puedeCambiarLugar && formulario.clienteId != null,
            ayuda = when {
                formulario.lugarBloqueado -> "No se puede cambiar: la visita ya tiene equipos revisados"
                formulario.clienteId == null -> "Primero elige el cliente"
                else -> instalacionElegida?.direccion
            }
        )
    }
}

@Composable
private fun SeccionObservacionesYBotones(
    formulario: VisitaFormEstado,
    viewModel: VisitaFormViewModel,
    onCancelar: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        CampoTexto(
            valor = formulario.observaciones,
            onValorCambia = viewModel::onObservacionesCambia,
            etiqueta = "Observaciones (opcional)",
            icono = Icons.Default.EditNote,
            error = null,
            ayuda = "${formulario.observaciones.length}/${Validaciones.MAXIMO_TEXTO}",
            unaLinea = false
        )
        formulario.mensajeError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (formulario.errores.hayErrores()) {
            Text("Revisa los campos marcados en rojo", color = MaterialTheme.colorScheme.error)
        }
        BotonConCarga(
            texto = if (formulario.esEdicion) "Guardar cambios" else "Guardar y agregar equipos",
            cargando = formulario.guardando,
            onClick = viewModel::guardarVisita
        )
        OutlinedButton(onClick = onCancelar, modifier = Modifier.fillMaxWidth()) { Text("Cancelar") }
    }
}
