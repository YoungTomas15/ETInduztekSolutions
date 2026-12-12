package duoc.induzteksolutions.repository.models

import androidx.room.Embedded
import androidx.room.Relation

// Resultados de consultas con JOIN o @Relation: no son tablas, Room los arma con las columnas del SELECT.

data class VisitaListado(
    val id: Long,
    val tecnico: String,
    val fechaHora: Long,
    val finalizada: Boolean,
    val sincronizado: Boolean,
    val instalacion: String,
    val cliente: String,
    val cantidadEquipos: Int,
    val cantidadMalos: Int
)

data class RevisionDetalle(
    val id: Long,
    val equipoId: Long,
    val codigo: String,
    val tipo: String,
    val estado: String,
    val justificacion: String?,
    val fotoUri: String?
)

data class MedicionAnterior(
    val valor: Double,
    val unidad: String,
    val fechaHora: Long
)

data class EquipoListado(
    val id: Long,
    val codigo: String,
    val tipo: String,
    val marca: String,
    val modelo: String,
    val instalacion: String,
    val cliente: String,
    val cantidadRevisiones: Int,
    val ultimoEstado: String?
)

data class RevisionHistorial(
    val id: Long,
    val visitaId: Long,
    val fechaHora: Long,
    val tecnico: String,
    val estado: String,
    val justificacion: String?,
    val fotoUri: String?
)

data class ClienteConInstalaciones(
    @Embedded val cliente: Cliente,
    @Relation(parentColumn = "id", entityColumn = "clienteId")
    val instalaciones: List<Instalacion>
)
