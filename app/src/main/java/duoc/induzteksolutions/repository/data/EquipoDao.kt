package duoc.induzteksolutions.repository.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import duoc.induzteksolutions.repository.models.Equipo
import duoc.induzteksolutions.repository.models.EquipoListado
import duoc.induzteksolutions.repository.models.Medicion
import duoc.induzteksolutions.repository.models.RevisionHistorial
import kotlinx.coroutines.flow.Flow

@Dao
interface EquipoDao {

    @Query(
        """
        SELECT e.id, e.codigo, e.tipo, e.marca, e.modelo,
               i.nombre AS instalacion, c.nombre AS cliente,
               (SELECT COUNT(*) FROM revisiones r WHERE r.equipoId = e.id) AS cantidadRevisiones,
               (SELECT r.estado FROM revisiones r INNER JOIN visitas v ON v.id = r.visitaId
                WHERE r.equipoId = e.id ORDER BY v.fechaHora DESC LIMIT 1) AS ultimoEstado
        FROM equipos e
        INNER JOIN instalaciones i ON i.id = e.instalacionId
        INNER JOIN clientes c ON c.id = i.clienteId
        ORDER BY e.codigo ASC
        """
    )
    fun observarListado(): Flow<List<EquipoListado>>

    @Query(
        """
        SELECT r.id, r.visitaId, v.fechaHora, v.tecnico, r.estado, r.justificacion, r.fotoUri
        FROM revisiones r
        INNER JOIN visitas v ON v.id = r.visitaId
        WHERE r.equipoId = :equipoId
        ORDER BY v.fechaHora DESC
        """
    )
    fun observarHistorial(equipoId: Long): Flow<List<RevisionHistorial>>

    @Query(
        """
        SELECT m.* FROM mediciones m
        INNER JOIN revisiones r ON r.id = m.revisionId
        WHERE r.equipoId = :equipoId
        """
    )
    fun observarMediciones(equipoId: Long): Flow<List<Medicion>>

    @Query("SELECT * FROM equipos WHERE id = :equipoId")
    fun observarPorId(equipoId: Long): Flow<Equipo?>

    @Query("SELECT * FROM equipos WHERE id = :equipoId")
    suspend fun obtenerPorId(equipoId: Long): Equipo?

    @Query("SELECT * FROM equipos WHERE instalacionId = :instalacionId ORDER BY codigo ASC")
    suspend fun obtenerPorInstalacion(instalacionId: Long): List<Equipo>

    @Query("SELECT COUNT(*) FROM revisiones WHERE equipoId = :equipoId")
    suspend fun contarRevisiones(equipoId: Long): Int

    @Insert
    suspend fun insertar(equipo: Equipo)

    @Update
    suspend fun actualizar(equipo: Equipo)

    @Delete
    suspend fun eliminar(equipo: Equipo)
}
