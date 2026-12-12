package duoc.induzteksolutions.repository.network

import com.google.gson.annotations.SerializedName

// Objetos que viajan como JSON. Gson los convierte solo cuando los nombres coinciden con las
// claves del JSON; si no coinciden, la clave se indica con @SerializedName.

data class LoginRequest(
    val email: String,
    val clave: String
)

/** Cuerpo de POST y PUT /api/tecnicos. Al editar, una clave vacía mantiene la actual. */
data class TecnicoRequest(
    val nombre: String,
    val email: String,
    val clave: String?
)

/** El servidor nunca devuelve la clave. */
data class TecnicoRemoto(
    val id: Long,
    val nombre: String,
    val email: String
)

data class VisitaRemota(
    val id: Long? = null,
    val idLocal: Long,
    val tecnico: String,
    val fechaHora: Long,
    val cliente: String,
    val instalacion: String,
    val observaciones: String,
    val revisiones: List<RevisionRemota>
)

data class RevisionRemota(
    val codigoEquipo: String,
    val tipoEquipo: String,
    val estado: String,
    val justificacion: String?,
    val mediciones: String
)

data class ClimaRespuesta(
    val current: ClimaActual
)

data class ClimaActual(
    @SerializedName("temperature_2m") val temperatura: Double,
    @SerializedName("relative_humidity_2m") val humedad: Int
)
