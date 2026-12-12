package duoc.induzteksolutions.repository.models

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// Borrar una visita borra sus revisiones (CASCADE), pero un equipo con revisiones no se puede borrar
// (RESTRICT). El índice único impide revisar dos veces el mismo equipo en una visita.
@Entity(
    tableName = "revisiones",
    foreignKeys = [
        ForeignKey(
            entity = Visita::class,
            parentColumns = ["id"],
            childColumns = ["visitaId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Equipo::class,
            parentColumns = ["id"],
            childColumns = ["equipoId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["visitaId", "equipoId"], unique = true),
        Index(value = ["equipoId"])
    ]
)
data class Revision(
    @PrimaryKey(autoGenerate = true) val id: Long = ID_NUEVO,
    val visitaId: Long,
    val equipoId: Long,
    val estado: String,   // nombre del enum EstadoEquipo
    val justificacion: String?,
    val fotoUri: String? = null
)
