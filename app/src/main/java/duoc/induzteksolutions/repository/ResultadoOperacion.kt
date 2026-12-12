package duoc.induzteksolutions.repository

import android.database.sqlite.SQLiteConstraintException

/** Resultado de guardar o eliminar en la base de datos local. */
sealed interface ResultadoOperacion<out T> {
    data class Exito<T>(val valor: T) : ResultadoOperacion<T>
    data class Error(val mensaje: String) : ResultadoOperacion<Nothing>
}

/**
 * Las reglas de la base de datos (código único, llaves foráneas RESTRICT) se rompen con una
 * SQLiteConstraintException. Aquí se traduce a un mensaje que el técnico entiende.
 */
internal suspend fun <T> ejecutarEnBaseDeDatos(
    mensajeSiSeRompeUnaRegla: String,
    operacion: suspend () -> T
): ResultadoOperacion<T> =
    try {
        ResultadoOperacion.Exito(operacion())
    } catch (reglaRota: SQLiteConstraintException) {
        ResultadoOperacion.Error(mensajeSiSeRompeUnaRegla)
    }
