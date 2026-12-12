package duoc.induzteksolutions.view.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.automirrored.filled.Label
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import duoc.induzteksolutions.repository.models.TipoEquipo
import duoc.induzteksolutions.view.utils.AnimacionEntradaFormulario
import duoc.induzteksolutions.view.utils.BotonConCarga
import duoc.induzteksolutions.view.utils.CampoTexto
import duoc.induzteksolutions.view.utils.PantallaCargando
import duoc.induzteksolutions.view.utils.SelectorLista
import duoc.induzteksolutions.view.utils.sacudirAlFallar
import duoc.induzteksolutions.viewmodels.EquipoFormViewModel

@Composable
fun EquipoFormScreen(viewModel: EquipoFormViewModel, onListo: () -> Unit) {
    val formulario by viewModel.estado.collectAsStateWithLifecycle()
    val clientes by viewModel.clientes.collectAsStateWithLifecycle()

    LaunchedEffect(formulario.guardado) {
        if (formulario.guardado) onListo()
    }

    if (formulario.cargando) {
        PantallaCargando()
        return
    }

    AnimacionEntradaFormulario {
        Column(
            Modifier
                .fillMaxSize()
                .sacudirAlFallar(formulario.intentosFallidos)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CampoTexto(
                valor = formulario.codigo,
                onValorCambia = viewModel::onCodigoCambia,
                etiqueta = "Código",
                icono = Icons.Default.QrCode,
                error = formulario.errores.codigo,
                ayuda = "Ejemplo: TR-0001"
            )
            SelectorLista(
                etiqueta = "Tipo de equipo",
                icono = Icons.Default.Category,
                opciones = TipoEquipo.entries,
                seleccionada = formulario.tipo,
                textoOpcion = { it.nombre },
                onSeleccion = viewModel::onTipoCambia,
                error = formulario.errores.tipo,
                habilitado = !formulario.tipoBloqueado,
                ayuda = if (formulario.tipoBloqueado) "No se puede cambiar: el equipo ya tiene pruebas" else null
            )
            CampoTexto(
                valor = formulario.marca,
                onValorCambia = viewModel::onMarcaCambia,
                etiqueta = "Marca",
                icono = Icons.Default.Sell,
                error = formulario.errores.marca
            )
            CampoTexto(
                valor = formulario.modelo,
                onValorCambia = viewModel::onModeloCambia,
                etiqueta = "Modelo",
                icono = Icons.AutoMirrored.Filled.Label,
                error = formulario.errores.modelo
            )
            SelectorLista(
                etiqueta = "Cliente",
                icono = Icons.Default.Business,
                opciones = clientes,
                seleccionada = clientes.find { it.id == formulario.clienteId },
                textoOpcion = { it.nombre },
                onSeleccion = { viewModel.onClienteCambia(it.id) },
                error = formulario.errores.cliente
            )
            SelectorLista(
                etiqueta = "Instalación",
                icono = Icons.Default.Factory,
                opciones = formulario.instalaciones,
                seleccionada = formulario.instalaciones.find { it.id == formulario.instalacionId },
                textoOpcion = { it.nombre },
                onSeleccion = { viewModel.onInstalacionCambia(it.id) },
                error = formulario.errores.instalacion,
                habilitado = formulario.clienteId != null,
                ayuda = if (formulario.clienteId == null) "Primero elige el cliente" else null
            )
            formulario.mensajeError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            BotonConCarga(
                texto = if (formulario.esEdicion) "Guardar cambios" else "Crear equipo",
                cargando = formulario.guardando,
                onClick = viewModel::guardarEquipo
            )
            OutlinedButton(onClick = onListo, modifier = Modifier.fillMaxWidth()) { Text("Cancelar") }
        }
    }
}
