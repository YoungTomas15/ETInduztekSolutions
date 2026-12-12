package duoc.induzteksolutions.repository.data

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import duoc.induzteksolutions.repository.models.Tecnico

@Dao
interface TecnicoDao {

    @Query("SELECT * FROM tecnicos WHERE email = :email AND clave = :clave LIMIT 1")
    suspend fun buscarPorCredenciales(email: String, clave: String): Tecnico?

    @Query("SELECT * FROM tecnicos WHERE id = :tecnicoId")
    suspend fun obtenerPorId(tecnicoId: Long): Tecnico?

    @Upsert
    suspend fun guardar(tecnico: Tecnico)

    @Query("DELETE FROM tecnicos WHERE id = :tecnicoId")
    suspend fun eliminar(tecnicoId: Long)
}
