package duoc.induzteksolutions.repository.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import duoc.induzteksolutions.repository.models.Cliente
import duoc.induzteksolutions.repository.models.ClienteConInstalaciones
import kotlinx.coroutines.flow.Flow

@Dao
interface ClienteDao {

    @Query("SELECT * FROM clientes ORDER BY nombre ASC")
    fun observarTodos(): Flow<List<Cliente>>

    @Transaction
    @Query("SELECT * FROM clientes ORDER BY nombre ASC")
    fun observarConInstalaciones(): Flow<List<ClienteConInstalaciones>>

    @Query("SELECT * FROM clientes WHERE id = :clienteId")
    suspend fun obtenerPorId(clienteId: Long): Cliente?

    @Insert
    suspend fun insertar(cliente: Cliente)

    @Update
    suspend fun actualizar(cliente: Cliente)

    @Delete
    suspend fun eliminar(cliente: Cliente)
}
