package duoc.induzteksolutions.repository.models

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// El código es único porque es la llave de trazabilidad: con él se arma el historial del equipo.
@Entity(
    tableName = "equipos",
    foreignKeys = [
        ForeignKey(
            entity = Instalacion::class,
            parentColumns = ["id"],
            childColumns = ["instalacionId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["codigo"], unique = true),
        Index(value = ["instalacionId"])
    ]
)
data class Equipo(
    @PrimaryKey(autoGenerate = true) val id: Long = ID_NUEVO,
    val instalacionId: Long,
    val codigo: String,
    val tipo: String,   // nombre del enum TipoEquipo, ej. "TRANSFORMADOR"
    val marca: String,
    val modelo: String
)
