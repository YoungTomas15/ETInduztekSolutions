package duoc.induzteksolutions.view.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.ElectricalServices
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.AssistChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import duoc.induzteksolutions.repository.models.EstadoEquipo
import duoc.induzteksolutions.repository.models.MedicionAnterior
import duoc.induzteksolutions.repository.models.buscarTipo
import duoc.induzteksolutions.view.utils.AnimacionEntradaFormulario
import duoc.induzteksolutions.view.utils.BotonConCarga
import duoc.induzteksolutions.view.utils.CameraCapture
import duoc.induzteksolutions.view.utils.CampoTexto
import duoc.induzteksolutions.view.utils.MensajeCentrado
import duoc.induzteksolutions.view.utils.PantallaCargando
import duoc.induzteksolutions.view.utils.PhotoBox
import duoc.induzteksolutions.view.utils.SelectorEstado
import duoc.induzteksolutions.view.utils.SelectorLista
import duoc.induzteksolutions.view.utils.esPantallaAncha
import duoc.induzteksolutions.view.utils.formatearFecha
import duoc.induzteksolutions.view.utils.formatearNumero
import duoc.induzteksolutions.view.utils.sacudirAlFallar
import duoc.induzteksolutions.viewmodels.RevisionFormEstado
import duoc.induzteksolutions.viewmodels.RevisionFormViewModel
import duoc.induzteksolutions.viewmodels.Validaciones

private const val CARPETA_EVIDENCIAS = "evidencias"

/** Agrega un equipo revisado a la visita, o edita uno ya revisado (equipo fijo, el resto precargado). */
@Composable
fun RevisionFormScreen(viewModel: RevisionFormViewModel, onListo: () -> Unit) {
    val formulario by viewModel.estado.collectAsStateWithLifecycle()
    var mostrarCamara by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(formulario.guardada) {
        if (formulario.guardada) onListo()
    }

    when {
        mostrarCamara -> CameraCapture(
            carpeta = CARPETA_EVIDENCIAS,
            onFotoTomada = { uri ->
                viewModel.onFotoTomada(uri.toString())
                mostrarCamara = false
            },
            onCerrar = { mostrarCamara = false }
        )
        formulario.cargando -> PantallaCargando()
        formulario.mensajeError != null && formulario.equiposDisponibles.isEmpty() ->
            MensajeCentrado(formulario.mensajeError.orEmpty())
        formulario.equiposDisponibles.isEmpty() -> TodosLosEquiposRevisados(onVolver = onListo)
        else -> AnimacionEntradaFormulario {
            val modificador = Modifier
                .fillMaxSize()
                .sacudirAlFallar(formulario.intentosFallidos)
                .padding(16.dp)

            if (esPantallaAncha()) {
                Row(modificador, horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                        SeccionEquipoYEstado(formulario, viewModel, onTomarFoto = { mostrarCamara = true })
                    }
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                        SeccionMedicionesYBotones(formulario, viewModel, onCancelar = onListo)
                    }
                }
            } else {
                Column(modificador.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    SeccionEquipoYEstado(formulario, viewModel, onTomarFoto = { mostrarCamara = true })
                    SeccionMedicionesYBotones(formulario, viewModel, onCancelar = onListo)
                }
            }
        }
    }
}

@Composable
private fun TodosLosEquiposRevisados(onVolver: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Ya revisaste todos los equipos de esta instalación.", textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        OutlinedButton(onClick = onVolver) { Text("Volver al protocolo") }
    }
}

@Composable
private fun SeccionEquipoYEstado(
    formulario: RevisionFormEstado,
    viewModel: RevisionFormViewModel,
    onTomarFoto: () -> Unit
) {
    val equipoElegido = formulario.equipoElegido
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SelectorLista(
            etiqueta = "Equipo revisado",
            icono = Icons.Default.ElectricalServices,
            opciones = formulario.equiposDisponibles,
            seleccionada = equipoElegido,
            textoOpcion = { "${it.codigo} · ${buscarTipo(it.tipo)?.nombre ?: it.tipo}" },
            onSeleccion = { viewModel.onEquipoCambia(it.id) },
            error = formulario.errores.equipo,
            habilitado = !formulario.esEdicion,
            ayuda = if (formulario.esEdicion) "Al editar no se cambia el equipo" else null
        )
        equipoElegido?.let { AssistChip(onClick = {}, label = { Text("${it.marca} · ${it.modelo}") }) }

        SelectorEstado(
            seleccionado = formulario.estado,
            onSeleccion = viewModel::onEstadoCambia,
            error = formulario.errores.estado
        )
        AnimatedVisibility(visible = formulario.estado == EstadoEquipo.MALO) {
            CampoTexto(
                valor = formulario.justificacion,
                onValorCambia = viewModel::onJustificacionCambia,
                etiqueta = "¿Por qué está malo? (obligatorio)",
                icono = Icons.Default.EditNote,
                error = formulario.errores.justificacion,
                ayuda = "${formulario.justificacion.length}/${Validaciones.MAXIMO_TEXTO}",
                unaLinea = false
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            PhotoBox(fotoUri = formulario.fotoUri, onTomarFoto = onTomarFoto)
            if (formulario.fotoUri != null) {
                TextButton(onClick = viewModel::onFotoEliminada) { Text("Quitar foto") }
            }
        }
    }
}

@Composable
private fun SeccionMedicionesYBotones(
    formulario: RevisionFormEstado,
    viewModel: RevisionFormViewModel,
    onCancelar: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (formulario.mediciones.isNotEmpty()) {
            Text(
                text = if (formulario.medicionesObligatorias) "Mediciones (obligatorias)"
                else "Mediciones (opcionales si el equipo está malo)",
                style = MaterialTheme.typography.titleMedium
            )
            formulario.mediciones.forEachIndexed { posicion, campo ->
                CampoTexto(
                    valor = campo.valor,
                    onValorCambia = { texto -> viewModel.onMedicionCambia(posicion, texto) },
                    etiqueta = campo.parametro.nombre,
                    icono = Icons.Default.Speed,
                    error = campo.error,
                    sufijo = campo.parametro.unidad,
                    ayuda = textoMedicionAnterior(campo.anterior),
                    tipoTeclado = KeyboardType.Decimal
                )
            }
        }
        formulario.mensajeError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (formulario.intentosFallidos > 0 && formulario.hayCamposConError) {
            Text("Revisa los campos marcados en rojo", color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(8.dp))
        BotonConCarga(
            texto = if (formulario.esEdicion) "Guardar cambios" else "Guardar equipo",
            cargando = formulario.guardando,
            onClick = viewModel::guardarRevision
        )
        OutlinedButton(onClick = onCancelar, modifier = Modifier.fillMaxWidth()) { Text("Cancelar") }
    }
}

private fun textoMedicionAnterior(anterior: MedicionAnterior?): String =
    if (anterior == null) "Sin mediciones anteriores"
    else "Anterior: ${formatearNumero(anterior.valor)} ${anterior.unidad} (${formatearFecha(anterior.fechaHora)})"
