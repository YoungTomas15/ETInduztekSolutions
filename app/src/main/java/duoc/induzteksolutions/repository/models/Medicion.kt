package duoc.induzteksolutions.repository.models

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "mediciones",
    foreignKeys = [
        ForeignKey(
            entity = Revision::class,
            parentColumns = ["id"],
            childColumns = ["revisionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["revisionId"])]
)
data class Medicion(
    @PrimaryKey(autoGenerate = true) val id: Long = ID_NUEVO,
    val revisionId: Long,
    val parametro: String,   // código del Parametro del catálogo, ej. "AISLAMIENTO"
    val valor: Double,
    val unidad: String
)
