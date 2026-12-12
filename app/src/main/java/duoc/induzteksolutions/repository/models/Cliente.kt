package duoc.induzteksolutions.repository.models

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Room asigna el id al insertar: un registro con id 0 todavía no existe en la base de datos. */
const val ID_NUEVO = 0L

@Entity(tableName = "clientes")
data class Cliente(
    @PrimaryKey(autoGenerate = true) val id: Long = ID_NUEVO,
    val nombre: String,
    val rut: String
)
