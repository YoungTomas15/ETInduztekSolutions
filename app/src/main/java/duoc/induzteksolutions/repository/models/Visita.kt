package duoc.induzteksolutions.repository.models

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "visitas",
    foreignKeys = [
        ForeignKey(
            entity = Instalacion::class,
            parentColumns = ["id"],
            childColumns = ["instalacionId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index(value = ["instalacionId"])]
)
data class Visita(
    @PrimaryKey(autoGenerate = true) val id: Long = ID_NUEVO,
    val instalacionId: Long,
    val tecnico: String,
    val fechaHora: Long,
    val observaciones: String,
    val finalizada: Boolean = false,
    val sincronizado: Boolean = false,
    val idServidor: Long? = null
)

val Visita.estaEnServidor: Boolean get() = idServidor != null

val Visita.puedeSincronizarse: Boolean get() = finalizada && !sincronizado
