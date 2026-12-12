package duoc.induzteksolutions.repository.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import duoc.induzteksolutions.repository.models.Medicion
import duoc.induzteksolutions.repository.models.MedicionAnterior
import duoc.induzteksolutions.repository.models.Revision
import duoc.induzteksolutions.repository.models.RevisionDetalle
import duoc.induzteksolutions.repository.models.Visita
import duoc.induzteksolutions.repository.models.VisitaListado
import kotlinx.coroutines.flow.Flow

// Es "abstract class" y no "interface" para poder escribir funciones @Transaction propias:
// la revisión y sus mediciones se guardan juntas, o no se guarda nada.
@Dao
abstract class VisitaDao {

    @Query(
        """
        SELECT v.id, v.tecnico, v.fechaHora, v.finalizada, v.sincronizado,
               i.nombre AS instalacion, c.nombre AS cliente,
               (SELECT COUNT(*) FROM revisiones r WHERE r.visitaId = v.id) AS cantidadEquipos,
               (SELECT COUNT(*) FROM revisiones r WHERE r.visitaId = v.id AND r.estado = 'MALO') AS cantidadMalos
        FROM visitas v
        INNER JOIN instalaciones i ON i.id = v.instalacionId
        INNER JOIN clientes c ON c.id = i.clienteId
        ORDER BY v.fechaHora DESC
        """
    )
    abstract fun observarListado(): Flow<List<VisitaListado>>

    @Query("SELECT * FROM visitas WHERE id = :visitaId")
    abstract fun observarPorId(visitaId: Long): Flow<Visita?>

    @Query("SELECT * FROM visitas WHERE id = :visitaId")
    abstract suspend fun obtenerPorId(visitaId: Long): Visita?

    @Insert
    abstract suspend fun insertar(visita: Visita): Long

    @Update
    abstract suspend fun actualizar(visita: Visita)

    @Delete
    abstract suspend fun eliminar(visita: Visita)

    @Query("UPDATE visitas SET finalizada = 1 WHERE id = :visitaId")
    abstract suspend fun finalizar(visitaId: Long)

    @Query("UPDATE visitas SET sincronizado = 1, idServidor = :idServidor WHERE id = :visitaId")
    abstract suspend fun marcarSincronizada(visitaId: Long, idServidor: Long)

    @Query("SELECT * FROM revisiones WHERE id = :revisionId")
    abstract suspend fun obtenerRevision(revisionId: Long): Revision?

    @Query("SELECT equipoId FROM revisiones WHERE visitaId = :visitaId")
    abstract suspend fun obtenerEquiposRevisados(visitaId: Long): List<Long>

    @Query(
        """
        SELECT r.id, r.equipoId, e.codigo, e.tipo, r.estado, r.justificacion, r.fotoUri
        FROM revisiones r
        INNER JOIN equipos e ON e.id = r.equipoId
        WHERE r.visitaId = :visitaId
        ORDER BY e.codigo ASC
        """
    )
    abstract fun observarRevisiones(visitaId: Long): Flow<List<RevisionDetalle>>

    @Insert
    protected abstract suspend fun insertarRevision(revision: Revision): Long

    @Update
    protected abstract suspend fun actualizarRevision(revision: Revision)

    @Query("DELETE FROM revisiones WHERE id = :revisionId")
    abstract suspend fun eliminarRevision(revisionId: Long)

    @Transaction
    open suspend fun insertarRevisionConMediciones(revision: Revision, mediciones: List<Medicion>) {
        val revisionId = insertarRevision(revision)
        insertarMediciones(mediciones.map { it.copy(revisionId = revisionId) })
    }

    @Transaction
    open suspend fun reemplazarRevisionConMediciones(revision: Revision, mediciones: List<Medicion>) {
        actualizarRevision(revision)
        eliminarMedicionesDeRevision(revision.id)
        insertarMediciones(mediciones.map { it.copy(revisionId = revision.id) })
    }

    @Query(
        """
        SELECT m.* FROM mediciones m
        INNER JOIN revisiones r ON r.id = m.revisionId
        WHERE r.visitaId = :visitaId
        """
    )
    abstract fun observarMediciones(visitaId: Long): Flow<List<Medicion>>

    @Query("SELECT * FROM mediciones WHERE revisionId = :revisionId")
    abstract suspend fun obtenerMedicionesDeRevision(revisionId: Long): List<Medicion>

    @Insert
    protected abstract suspend fun insertarMediciones(mediciones: List<Medicion>)

    @Query("DELETE FROM mediciones WHERE revisionId = :revisionId")
    protected abstract suspend fun eliminarMedicionesDeRevision(revisionId: Long)

    @Query(
        """
        SELECT m.valor, m.unidad, v.fechaHora
        FROM mediciones m
        INNER JOIN revisiones r ON r.id = m.revisionId
        INNER JOIN visitas v ON v.id = r.visitaId
        WHERE r.equipoId = :equipoId AND m.parametro = :parametro AND v.id != :visitaActualId
        ORDER BY v.fechaHora DESC
        LIMIT 1
        """
    )
    abstract suspend fun obtenerMedicionAnterior(equipoId: Long, parametro: String, visitaActualId: Long): MedicionAnterior?
}
