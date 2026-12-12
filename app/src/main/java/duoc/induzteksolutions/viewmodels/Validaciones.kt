package duoc.induzteksolutions.viewmodels

import duoc.induzteksolutions.repository.models.EstadoEquipo

/**
 * Reglas de validación de los formularios. Son funciones puras (no conocen Android ni Compose),
 * por eso se prueban con JUnit. Cada una devuelve el mensaje de error, o null si el valor es válido.
 */
object Validaciones {

    const val MINIMO_JUSTIFICACION = 10
    const val MINIMO_CLAVE = 6
    const val MAXIMO_TEXTO = 300
    private const val MAXIMA_MEDICION = 1_000_000.0

    private val FORMATO_EMAIL = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val FORMATO_RUT = Regex("^(\\d{1,2}\\.?\\d{3}\\.?\\d{3})-([\\dkK])$")
    private val FORMATO_CODIGO_EQUIPO = Regex("^[A-Z]{2,3}-\\d{4}$")

    fun validarEmail(email: String): String? = when {
        email.isBlank() -> "Ingresa tu email"
        !FORMATO_EMAIL.matches(email.trim()) -> "Email inválido"
        else -> null
    }

    fun validarClave(clave: String): String? =
        if (clave.isBlank()) "Ingresa tu contraseña" else null

    /** Al crear un técnico la clave es obligatoria; al editarlo, vacía significa "no cambiarla". */
    fun validarClaveNueva(clave: String, obligatoria: Boolean): String? = when {
        clave.isBlank() -> if (obligatoria) "Ingresa una contraseña" else null
        clave.length < MINIMO_CLAVE -> "Mínimo $MINIMO_CLAVE caracteres"
        else -> null
    }

    fun validarTextoObligatorio(texto: String, nombreDelCampo: String): String? =
        if (texto.isBlank()) "Ingresa $nombreDelCampo" else null

    fun validarSeleccion(idElegido: Long?, nombreDelCampo: String): String? =
        if (idElegido == null) "Selecciona $nombreDelCampo" else null

    fun validarEstado(estado: EstadoEquipo?): String? =
        if (estado == null) "Indica si el equipo está bueno o malo" else null

    /** Si el equipo está MALO, el técnico debe explicar por qué. */
    fun validarJustificacion(estado: EstadoEquipo?, texto: String): String? {
        if (estado != EstadoEquipo.MALO) return null
        val justificacion = texto.trim()
        return when {
            justificacion.isBlank() -> "Justifica por qué el equipo está en mal estado"
            justificacion.length < MINIMO_JUSTIFICACION -> "Mínimo $MINIMO_JUSTIFICACION caracteres"
            else -> null
        }
    }

    /** Obligatoria si el equipo está BUENO; si está MALO puede quedar vacía porque a veces no se puede probar. */
    fun validarMedicion(texto: String, obligatoria: Boolean): String? {
        if (texto.isBlank()) return if (obligatoria) "Dato obligatorio" else null
        val valor = convertirDecimal(texto) ?: return "Ingresa un número válido"
        return when {
            valor < 0.0 -> "No puede ser negativo"
            valor > MAXIMA_MEDICION -> "Fuera de rango (máx. 1.000.000)"
            else -> null
        }
    }

    fun validarCodigoEquipo(codigo: String): String? = when {
        codigo.isBlank() -> "Ingresa el código"
        !FORMATO_CODIGO_EQUIPO.matches(codigo) -> "Formato: TR-0001"
        else -> null
    }

    fun validarRut(rut: String): String? {
        if (rut.isBlank()) return "Ingresa el RUT"
        val partes = FORMATO_RUT.matchEntire(rut.trim()) ?: return "Formato: 12.345.678-9"
        val (numero, digitoIngresado) = partes.destructured
        val digitoCorrecto = calcularDigitoVerificador(numero.replace(".", ""))
        return if (digitoIngresado.uppercase() == digitoCorrecto.toString()) null
        else "El dígito verificador no corresponde"
    }

    /** Algoritmo módulo 11 del RUT chileno: multiplica por 2, 3, 4, 5, 6, 7, 2, 3... de derecha a izquierda. */
    fun calcularDigitoVerificador(numeroRut: String): Char {
        val suma = numeroRut.reversed()
            .mapIndexed { posicion, digito -> digito.digitToInt() * (2 + posicion % 6) }
            .sum()
        return when (val resultado = 11 - suma % 11) {
            11 -> '0'
            10 -> 'K'
            else -> resultado.digitToChar()
        }
    }

    fun validarLatitud(texto: String): String? = validarRango(texto, -90.0..90.0, "La latitud va de -90 a 90")

    fun validarLongitud(texto: String): String? = validarRango(texto, -180.0..180.0, "La longitud va de -180 a 180")

    private fun validarRango(texto: String, rango: ClosedFloatingPointRange<Double>, mensajeFueraDeRango: String): String? {
        if (texto.isBlank()) return "Dato obligatorio"
        val valor = convertirDecimal(texto) ?: return "Ingresa un número válido"
        return if (valor in rango) null else mensajeFueraDeRango
    }

    /** "1200,5" o "1200.5" -> 1200.5; null si no es un número. */
    fun convertirDecimal(texto: String): Double? = texto.trim().replace(',', '.').toDoubleOrNull()

    /** 1200.0 -> "1200"; 4.8 -> "4,8". Es el formato en que el técnico escribe los números. */
    fun decimalParaEditar(valor: Double): String =
        if (valor % 1.0 == 0.0) valor.toLong().toString() else valor.toString().replace('.', ',')

    /** Deja solo dígitos y un separador decimal (coma), así no se pueden escribir letras en un campo numérico. */
    fun limpiarDecimal(texto: String, maximoLargo: Int = 10, permitirNegativo: Boolean = false): String {
        val limpio = StringBuilder()
        var separadorUsado = false
        texto.forEach { caracter ->
            when {
                caracter.isDigit() -> limpio.append(caracter)
                caracter == '-' && permitirNegativo && limpio.isEmpty() -> limpio.append(caracter)
                (caracter == ',' || caracter == '.') && !separadorUsado -> {
                    limpio.append(',')
                    separadorUsado = true
                }
            }
        }
        return limpio.toString().take(maximoLargo)
    }

    /** Variación porcentual respecto a la medición anterior; null si no hay con qué comparar. */
    fun variacionPorcentual(actual: Double, anterior: Double?): Double? =
        if (anterior == null || anterior == 0.0) null else (actual - anterior) / anterior * 100.0
}
