package duoc.induzteksolutions.repository.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import duoc.induzteksolutions.repository.models.Instalacion

@Dao
interface InstalacionDao {

    @Query("SELECT * FROM instalaciones WHERE clienteId = :clienteId ORDER BY nombre ASC")
    suspend fun obtenerPorCliente(clienteId: Long): List<Instalacion>

    @Query("SELECT * FROM instalaciones WHERE id = :instalacionId")
    suspend fun obtenerPorId(instalacionId: Long): Instalacion?

    @Insert
    suspend fun insertar(instalacion: Instalacion)

    @Update
    suspend fun actualizar(instalacion: Instalacion)

    @Delete
    suspend fun eliminar(instalacion: Instalacion)
}
