package duoc.induzteksolutions.repository.models

// Catálogo FIJO de tipos de equipo y lo que se mide en cada uno.
// Vive en código (no en la base de datos): el técnico no escribe el tipo, lo elige => menos errores.

data class Parametro(
    val codigo: String,   // se guarda en la tabla mediciones
    val nombre: String,   // se muestra en pantalla
    val unidad: String
)

enum class TipoEquipo(val nombre: String, val parametros: List<Parametro>) {
    TRANSFORMADOR(
        nombre = "Transformador",
        parametros = listOf(
            Parametro("AISLAMIENTO", "Resistencia de aislamiento", "MΩ"),
            Parametro("RELACION", "Relación de transformación", "–"),
            Parametro("DEVANADOS", "Resistencia de devanados", "mΩ")
        )
    ),
    RELE(
        nombre = "Relé de protección",
        parametros = listOf(
            Parametro("PICKUP", "Corriente de pickup", "A"),
            Parametro("TIEMPO_OPERACION", "Tiempo de operación", "ms")
        )
    ),
    CELDA(
        nombre = "Celda",
        parametros = listOf(
            Parametro("CONTACTOS", "Resistencia de contactos", "µΩ"),
            Parametro("AISLAMIENTO", "Resistencia de aislamiento", "MΩ")
        )
    ),
    CABLE(
        nombre = "Cable",
        parametros = listOf(
            Parametro("AISLAMIENTO", "Resistencia de aislamiento", "MΩ"),
            Parametro("INDICE_POLARIZACION", "Índice de polarización", "–")
        )
    )
}

enum class EstadoEquipo(val texto: String) {
    BUENO("Bueno"),
    MALO("Malo")
}

/** Convierte el texto guardado en Room ("TRANSFORMADOR") al enum. Devuelve null si no existe. */
fun buscarTipo(texto: String): TipoEquipo? = TipoEquipo.entries.find { it.name == texto }

fun buscarEstado(texto: String?): EstadoEquipo? = EstadoEquipo.entries.find { it.name == texto }

/** Nombre legible de un parámetro guardado (ej. "AISLAMIENTO" -> "Resistencia de aislamiento"). */
fun nombreParametro(codigo: String): String =
    TipoEquipo.entries.flatMap { it.parametros }.find { it.codigo == codigo }?.nombre ?: codigo
