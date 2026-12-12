package duoc.induzteksolutions.repository.models

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// Copia local de los técnicos del servidor: permite iniciar sesión en terreno sin señal.
@Entity(
    tableName = "tecnicos",
    indices = [Index(value = ["email"], unique = true)]
)
data class Tecnico(
    @PrimaryKey(autoGenerate = true) val id: Long = ID_NUEVO,
    val nombre: String,
    val email: String,
    val clave: String   // sin hash: proyecto académico
)
