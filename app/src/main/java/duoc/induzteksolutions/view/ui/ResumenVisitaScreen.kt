package duoc.induzteksolutions.view.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import duoc.induzteksolutions.repository.models.EquipoRevisado
import duoc.induzteksolutions.repository.models.ResumenVisita
import duoc.induzteksolutions.repository.models.buscarEstado
import duoc.induzteksolutions.repository.models.buscarTipo
import duoc.induzteksolutions.repository.models.estaEnServidor
import duoc.induzteksolutions.repository.models.nombreParametro
import duoc.induzteksolutions.repository.models.puedeSincronizarse
import duoc.induzteksolutions.repository.network.ClimaRespuesta
import duoc.induzteksolutions.view.utils.BotonConCarga
import duoc.induzteksolutions.view.utils.DialogoConfirmacion
import duoc.induzteksolutions.view.utils.EtiquetaEstado
import duoc.induzteksolutions.view.utils.FilaDato
import duoc.induzteksolutions.view.utils.MensajeCentrado
import duoc.induzteksolutions.view.utils.MensajeInformativo
import duoc.induzteksolutions.view.utils.PantallaCargando
import duoc.induzteksolutions.view.utils.esPantallaAncha
import duoc.induzteksolutions.view.utils.formatearFecha
import duoc.induzteksolutions.view.utils.formatearNumero
import duoc.induzteksolutions.view.utils.rememberAccionConPermisoDeNotificaciones
import duoc.induzteksolutions.viewmodels.EstadoRemoto
import duoc.induzteksolutions.viewmodels.ResumenEstado
import duoc.induzteksolutions.viewmodels.ResumenViewModel

/** Lo que el usuario puede hacer desde el protocolo. Agruparlo evita pasar diez lambdas sueltas. */
private class AccionesResumen(
    val onEditarVisita: () -> Unit,
    val onAgregarEquipo: () -> Unit,
    val onEditarRevision: (revisionId: Long) -> Unit,
    val onQuitarRevision: (revisionId: Long) -> Unit,
    val onVerHistorial: (equipoId: Long) -> Unit,
    val onFinalizar: () -> Unit,
    val onSincronizar: () -> Unit,
    val onEliminarVisita: () -> Unit,
    val onOcultarMensaje: () -> Unit
)

@Composable
fun ResumenVisitaScreen(
    viewModel: ResumenViewModel,
    onEditarVisita: (visitaId: Long) -> Unit,
    onAgregarEquipo: (visitaId: Long) -> Unit,
    onEditarRevision: (visitaId: Long, revisionId: Long) -> Unit,
    onVerHistorial: (equipoId: Long) -> Unit,
    onVisitaEliminada: () -> Unit
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val mensaje by viewModel.mensaje.collectAsStateWithLifecycle()
    val clima by viewModel.clima.collectAsStateWithLifecycle()
    val sincronizando by viewModel.sincronizando.collectAsStateWithLifecycle()
    val visitaEliminada by viewModel.visitaEliminada.collectAsStateWithLifecycle()
    val ejecutarConPermisoDeNotificaciones = rememberAccionConPermisoDeNotificaciones()

    LaunchedEffect(visitaEliminada) {
        if (visitaEliminada) onVisitaEliminada()
    }

    when (val estadoActual = estado) {
        ResumenEstado.Cargando -> PantallaCargando()
        ResumenEstado.NoEncontrada -> MensajeCentrado("Esta visita ya no existe.")
        is ResumenEstado.Listo -> {
            val visitaId = estadoActual.resumen.visita.id
            ContenidoResumen(
                resumen = estadoActual.resumen,
                mensaje = mensaje,
                clima = clima,
                sincronizando = sincronizando,
                acciones = AccionesResumen(
                    onEditarVisita = { onEditarVisita(visitaId) },
                    onAgregarEquipo = { onAgregarEquipo(visitaId) },
                    onEditarRevision = { revisionId -> onEditarRevision(visitaId, revisionId) },
                    onQuitarRevision = viewModel::eliminarRevision,
                    onVerHistorial = onVerHistorial,
                    onFinalizar = viewModel::finalizarVisita,
                    onSincronizar = { ejecutarConPermisoDeNotificaciones(viewModel::sincronizarVisita) },
                    onEliminarVisita = viewModel::eliminarVisita,
                    onOcultarMensaje = viewModel::limpiarMensaje
                )
            )
        }
    }
}

@Composable
private fun ContenidoResumen(
    resumen: ResumenVisita,
    mensaje: String?,
    clima: EstadoRemoto<ClimaRespuesta>,
    sincronizando: Boolean,
    acciones: AccionesResumen
) {
    // rememberSaveable: si se gira el teléfono con un diálogo abierto, el diálogo sigue abierto.
    var confirmarFinalizar by rememberSaveable { mutableStateOf(false) }
    var confirmarEliminarVisita by rememberSaveable { mutableStateOf(false) }
    var revisionPorQuitar by rememberSaveable { mutableStateOf<Long?>(null) }

    val accionesConConfirmacion = AccionesResumen(
        onEditarVisita = acciones.onEditarVisita,
        onAgregarEquipo = acciones.onAgregarEquipo,
        onEditarRevision = acciones.onEditarRevision,
        onQuitarRevision = { revisionId -> revisionPorQuitar = revisionId },
        onVerHistorial = acciones.onVerHistorial,
        onFinalizar = { confirmarFinalizar = true },
        onSincronizar = acciones.onSincronizar,
        onEliminarVisita = { confirmarEliminarVisita = true },
        onOcultarMensaje = acciones.onOcultarMensaje
    )

    if (esPantallaAncha()) {
        Row(Modifier.fillMaxSize().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                SeccionDatosYAcciones(resumen, mensaje, clima, sincronizando, accionesConConfirmacion)
            }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                SeccionEquiposRevisados(resumen, accionesConConfirmacion)
            }
        }
    } else {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SeccionDatosYAcciones(resumen, mensaje, clima, sincronizando, accionesConConfirmacion)
            SeccionEquiposRevisados(resumen, accionesConConfirmacion)
        }
    }

    if (confirmarFinalizar) {
        DialogoConfirmacion(
            titulo = "Finalizar visita",
            texto = "El protocolo quedará cerrado y ya no se podrán agregar, editar ni quitar equipos.",
            textoConfirmar = "Finalizar",
            icono = Icons.Default.TaskAlt,
            onConfirmar = {
                confirmarFinalizar = false
                acciones.onFinalizar()
            },
            onCancelar = { confirmarFinalizar = false }
        )
    }
    if (confirmarEliminarVisita) {
        DialogoConfirmacion(
            titulo = "Eliminar visita",
            texto = textoConfirmacionEliminarVisita(resumen),
            textoConfirmar = "Eliminar",
            icono = Icons.Default.DeleteForever,
            onConfirmar = {
                confirmarEliminarVisita = false
                acciones.onEliminarVisita()
            },
            onCancelar = { confirmarEliminarVisita = false }
        )
    }
    revisionPorQuitar?.let { revisionId ->
        val codigoEquipo = resumen.equipos.find { it.revision.id == revisionId }?.revision?.codigo.orEmpty()
        DialogoConfirmacion(
            titulo = "Quitar equipo",
            texto = "¿Quitar $codigoEquipo de esta visita? Se borrarán sus mediciones.",
            textoConfirmar = "Quitar",
            onConfirmar = {
                revisionPorQuitar = null
                acciones.onQuitarRevision(revisionId)
            },
            onCancelar = { revisionPorQuitar = null }
        )
    }
}

private fun textoConfirmacionEliminarVisita(resumen: ResumenVisita): String {
    val equipos = resumen.equipos.size
    val enServidor = if (resumen.visita.estaEnServidor) " También se eliminará del servidor." else ""
    return "Se borrará el protocolo N° ${resumen.visita.id} con sus $equipos equipo(s) revisado(s).$enServidor"
}

@Composable
private fun SeccionDatosYAcciones(
    resumen: ResumenVisita,
    mensaje: String?,
    clima: EstadoRemoto<ClimaRespuesta>,
    sincronizando: Boolean,
    acciones: AccionesResumen
) {
    val visita = resumen.visita
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TarjetaDatosVisita(resumen, onEditar = acciones.onEditarVisita)
        TarjetaClima(clima)
        MensajeInformativo(mensaje, onOcultar = acciones.onOcultarMensaje)
        if (visita.puedeSincronizarse) {
            BotonConCarga(
                texto = if (visita.estaEnServidor) "Sincronizar cambios" else "Sincronizar con el servidor",
                textoMientrasCarga = "Enviando...",
                cargando = sincronizando,
                icono = Icons.Default.CloudUpload,
                onClick = acciones.onSincronizar
            )
        }
        if (!visita.finalizada) {
            OutlinedButton(onClick = acciones.onAgregarEquipo, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Agregar equipo revisado")
            }
            Button(onClick = acciones.onFinalizar, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                Icon(Icons.Default.TaskAlt, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Finalizar visita")
            }
        }
        TextButton(onClick = acciones.onEliminarVisita, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.DeleteForever, contentDescription = null, tint = MaterialTheme.colorScheme.error)
            Spacer(Modifier.width(8.dp))
            Text("Eliminar visita", color = MaterialTheme.colorScheme.error)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TarjetaDatosVisita(resumen: ResumenVisita, onEditar: () -> Unit) {
    val visita = resumen.visita
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Protocolo N° ${visita.id}", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                IconButton(onClick = onEditar) { Icon(Icons.Default.Edit, contentDescription = "Editar visita") }
            }
            Spacer(Modifier.height(8.dp))
            FilaDato("Cliente", "${resumen.cliente.nombre} (${resumen.cliente.rut})")
            FilaDato("Instalación", resumen.instalacion.nombre)
            FilaDato("Dirección", resumen.instalacion.direccion)
            FilaDato("Técnico", visita.tecnico)
            FilaDato("Fecha", formatearFecha(visita.fechaHora))
            if (visita.observaciones.isNotBlank()) FilaDato("Observaciones", visita.observaciones)
            Spacer(Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (visita.finalizada) {
                    AssistChip(
                        onClick = {},
                        label = { Text("Finalizada") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) }
                    )
                }
                AssistChip(
                    onClick = {},
                    label = { Text(if (visita.sincronizado) "Sincronizado" else "Guardado en el teléfono") },
                    leadingIcon = {
                        Icon(if (visita.sincronizado) Icons.Default.CloudDone else Icons.Default.CloudOff, contentDescription = null)
                    }
                )
            }
        }
    }
}

// El clima viene de Open-Meteo. Si falla, solo se avisa: no bloquea el protocolo.
@Composable
private fun TarjetaClima(clima: EstadoRemoto<ClimaRespuesta>) {
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Thermostat, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Column {
                Text("Clima actual en la instalación", fontWeight = FontWeight.SemiBold)
                when (clima) {
                    EstadoRemoto.Cargando -> Text("Consultando...")
                    is EstadoRemoto.Disponible -> {
                        val climaActual = clima.datos.current
                        Text("${formatearNumero(climaActual.temperatura)} °C · Humedad ${climaActual.humedad} %")
                        Text(
                            "La humedad alta puede bajar la resistencia de aislamiento.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    is EstadoRemoto.NoDisponible ->
                        Text("No disponible (${clima.motivo.lowercase()})", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun SeccionEquiposRevisados(resumen: ResumenVisita, acciones: AccionesResumen) {
    val visitaAbierta = !resumen.visita.finalizada
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Equipos revisados (${resumen.equipos.size})", style = MaterialTheme.typography.titleMedium)
        if (resumen.equipos.isEmpty()) {
            Text("Todavía no hay equipos. Usa \"Agregar equipo revisado\".", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        resumen.equipos.forEach { equipo ->
            TarjetaEquipoRevisado(
                equipo = equipo,
                permiteCambios = visitaAbierta,
                onEditar = { acciones.onEditarRevision(equipo.revision.id) },
                onQuitar = { acciones.onQuitarRevision(equipo.revision.id) },
                onVerHistorial = { acciones.onVerHistorial(equipo.revision.equipoId) }
            )
        }
    }
}

@Composable
private fun TarjetaEquipoRevisado(
    equipo: EquipoRevisado,
    permiteCambios: Boolean,
    onEditar: () -> Unit,
    onQuitar: () -> Unit,
    onVerHistorial: () -> Unit
) {
    val revision = equipo.revision
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(revision.codigo, style = MaterialTheme.typography.titleMedium)
                    Text(
                        buscarTipo(revision.tipo)?.nombre ?: revision.tipo,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                EtiquetaEstado(buscarEstado(revision.estado))
            }
            revision.justificacion?.let { Text("Motivo: $it", color = MaterialTheme.colorScheme.error) }
            if (equipo.mediciones.isNotEmpty()) {
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                equipo.mediciones.forEach { medicion ->
                    FilaDato(nombreParametro(medicion.parametro), "${formatearNumero(medicion.valor)} ${medicion.unidad}")
                }
            }
            revision.fotoUri?.let { uri ->
                Spacer(Modifier.height(8.dp))
                AsyncImage(
                    model = uri,
                    contentDescription = "Evidencia de ${revision.codigo}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(96.dp).clip(RoundedCornerShape(8.dp))
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                IconButton(onClick = onVerHistorial) {
                    Icon(Icons.Default.History, contentDescription = "Ver historial de ${revision.codigo}")
                }
                if (permiteCambios) {
                    IconButton(onClick = onEditar) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar revisión de ${revision.codigo}")
                    }
                    IconButton(onClick = onQuitar) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Quitar ${revision.codigo}",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}
