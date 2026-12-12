package duoc.induzteksolutions.repository.models

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// RESTRICT: un cliente que todavía tiene instalaciones no se puede borrar (protege el historial).
@Entity(
    tableName = "instalaciones",
    foreignKeys = [
        ForeignKey(
            entity = Cliente::class,
            parentColumns = ["id"],
            childColumns = ["clienteId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index(value = ["clienteId"])]
)
data class Instalacion(
    @PrimaryKey(autoGenerate = true) val id: Long = ID_NUEVO,
    val clienteId: Long,
    val nombre: String,
    val direccion: String,
    val latitud: Double = 0.0,
    val longitud: Double = 0.0
)
