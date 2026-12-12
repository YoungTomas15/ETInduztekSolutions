package duoc.induzteksolutions.repository

import duoc.induzteksolutions.repository.data.VisitaDao
import duoc.induzteksolutions.repository.models.EquipoRevisado
import duoc.induzteksolutions.repository.models.ID_NUEVO
import duoc.induzteksolutions.repository.models.Medicion
import duoc.induzteksolutions.repository.models.MedicionAnterior
import duoc.induzteksolutions.repository.models.ResumenVisita
import duoc.induzteksolutions.repository.models.Revision
import duoc.induzteksolutions.repository.models.RevisionDetalle
import duoc.induzteksolutions.repository.models.Visita
import duoc.induzteksolutions.repository.models.VisitaListado
import duoc.induzteksolutions.repository.network.ApiService
import duoc.induzteksolutions.repository.network.ResultadoApi
import duoc.induzteksolutions.repository.network.VisitaRemota
import duoc.induzteksolutions.repository.network.aVisitaRemota
import duoc.induzteksolutions.repository.network.llamarApi
import duoc.induzteksolutions.repository.network.llamarApiSinRespuesta
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class VisitaRepository(
    private val visitaDao: VisitaDao,
    private val clienteRepository: ClienteRepository,
    private val api: ApiService
) {
    val visitas: Flow<List<VisitaListado>> = visitaDao.observarListado()

    suspend fun obtenerVisita(visitaId: Long): Visita? = visitaDao.obtenerPorId(visitaId)

    /** Se vuelve a emitir cada vez que cambia la visita, sus revisiones o sus mediciones. */
    fun observarResumen(visitaId: Long): Flow<ResumenVisita?> =
        combine(
            visitaDao.observarPorId(visitaId),
            visitaDao.observarRevisiones(visitaId),
            visitaDao.observarMediciones(visitaId)
        ) { visita, revisiones, mediciones ->
            visita?.let { armarResumen(it, revisiones, mediciones) }
        }

    private suspend fun armarResumen(
        visita: Visita,
        revisiones: List<RevisionDetalle>,
        mediciones: List<Medicion>
    ): ResumenVisita? {
        val instalacion = clienteRepository.obtenerInstalacion(visita.instalacionId) ?: return null
        val cliente = clienteRepository.obtenerCliente(instalacion.clienteId) ?: return null
        val equipos = revisiones.map { revision ->
            EquipoRevisado(revision, mediciones.filter { it.revisionId == revision.id })
        }
        return ResumenVisita(visita, instalacion, cliente, equipos)
    }

    suspend fun crearVisita(visita: Visita): ResultadoOperacion<Long> =
        ejecutarEnBaseDeDatos("No se pudo guardar la visita") { visitaDao.insertar(visita) }

    /** Un cambio deja la visita pendiente de enviar: el servidor todavía tiene la versión anterior. */
    suspend fun actualizarVisita(visita: Visita): ResultadoOperacion<Long> =
        ejecutarEnBaseDeDatos("No se pudo guardar la visita") {
            visitaDao.actualizar(visita.copy(sincronizado = false))
            visita.id
        }

    suspend fun finalizarVisita(visitaId: Long) = visitaDao.finalizar(visitaId)

    /** Si la visita está en el servidor se borra allá primero; si eso falla, no se borra en el teléfono. */
    suspend fun eliminarVisita(visita: Visita): ResultadoOperacion<Unit> {
        val idServidor = visita.idServidor
        if (idServidor != null) {
            val respuesta = llamarApiSinRespuesta { api.eliminarVisita(idServidor) }
            if (!respuesta.dejoDeExistirEnServidor()) {
                return ResultadoOperacion.Error("No se pudo eliminar del servidor: ${respuesta.mensaje.lowercase()}")
            }
        }
        visitaDao.eliminar(visita)
        return ResultadoOperacion.Exito(Unit)
    }

    private fun ResultadoApi<Unit>.dejoDeExistirEnServidor(): Boolean =
        this is ResultadoApi.Exito || (this is ResultadoApi.ErrorServidor && noExisteEnServidor)

    /** POST la primera vez; PUT cuando la visita ya existe en el servidor y se editó. */
    suspend fun sincronizar(resumen: ResumenVisita): ResultadoApi<VisitaRemota> {
        val visitaRemota = resumen.aVisitaRemota()
        val idServidor = resumen.visita.idServidor
        val resultado = if (idServidor == null) {
            llamarApi { api.enviarVisita(visitaRemota) }
        } else {
            val actualizacion = llamarApi { api.actualizarVisita(idServidor, visitaRemota) }
            // Si alguien la borró del servidor, se vuelve a crear en vez de perder los cambios.
            val fueBorradaDelServidor = (actualizacion as? ResultadoApi.ErrorServidor)?.noExisteEnServidor == true
            if (fueBorradaDelServidor) llamarApi { api.enviarVisita(visitaRemota) } else actualizacion
        }

        if (resultado is ResultadoApi.Exito) {
            resultado.datos.id?.let { idAsignado -> visitaDao.marcarSincronizada(resumen.visita.id, idAsignado) }
        }
        return resultado
    }

    suspend fun obtenerVisitasDelServidor(): ResultadoApi<List<VisitaRemota>> = llamarApi { api.obtenerVisitas() }

    suspend fun obtenerEquiposRevisados(visitaId: Long): List<Long> = visitaDao.obtenerEquiposRevisados(visitaId)

    suspend fun tieneEquiposRevisados(visitaId: Long): Boolean = obtenerEquiposRevisados(visitaId).isNotEmpty()

    suspend fun obtenerRevision(revisionId: Long): Revision? = visitaDao.obtenerRevision(revisionId)

    suspend fun obtenerMedicionesDe(revisionId: Long): List<Medicion> = visitaDao.obtenerMedicionesDeRevision(revisionId)

    suspend fun obtenerMedicionAnterior(equipoId: Long, parametro: String, visitaActualId: Long): MedicionAnterior? =
        visitaDao.obtenerMedicionAnterior(equipoId, parametro, visitaActualId)

    suspend fun guardarRevision(revision: Revision, mediciones: List<Medicion>): ResultadoOperacion<Unit> =
        ejecutarEnBaseDeDatos("Este equipo ya fue revisado en la visita") {
            if (revision.id == ID_NUEVO) visitaDao.insertarRevisionConMediciones(revision, mediciones)
            else visitaDao.reemplazarRevisionConMediciones(revision, mediciones)
        }

    suspend fun eliminarRevision(revisionId: Long) = visitaDao.eliminarRevision(revisionId)
}
