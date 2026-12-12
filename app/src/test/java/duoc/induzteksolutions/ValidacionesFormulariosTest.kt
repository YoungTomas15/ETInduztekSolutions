package duoc.induzteksolutions

import duoc.induzteksolutions.viewmodels.Validaciones
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/** Validaciones de los formularios de clientes, instalaciones, equipos y técnicos. */
class ValidacionesFormulariosTest {

    // --- RUT (módulo 11) ---
    @Test fun rutConDigitoCorrectoEsValido() = assertNull(Validaciones.validarRut("76.111.111-6"))
    @Test fun rutConDigitoKEsValido() = assertNull(Validaciones.validarRut("77.222.222-K"))
    @Test fun rutSinPuntosYConKMinusculaEsValido() = assertNull(Validaciones.validarRut("77222222-k"))
    @Test fun rutConDigitoIncorrectoEsError() =
        assertEquals("El dígito verificador no corresponde", Validaciones.validarRut("76.111.111-5"))
    @Test fun rutSinGuionEsError() = assertNotNull(Validaciones.validarRut("761111116"))
    @Test fun rutVacioEsError() = assertNotNull(Validaciones.validarRut(""))
    @Test fun digitoVerificadorDe11111111EsUno() = assertEquals('1', Validaciones.calcularDigitoVerificador("11111111"))

    // --- Coordenadas de la instalación ---
    @Test fun latitudDeSantiagoEsValida() = assertNull(Validaciones.validarLatitud("-33,45"))
    @Test fun latitudMayorA90EsError() = assertNotNull(Validaciones.validarLatitud("91"))
    @Test fun longitudMenorAMenos180EsError() = assertNotNull(Validaciones.validarLongitud("-181"))
    @Test fun coordenadaVaciaEsError() = assertNotNull(Validaciones.validarLongitud(""))
    @Test fun coordenadaPermiteSignoNegativo() =
        assertEquals("-33,4", Validaciones.limpiarDecimal("-33.4", permitirNegativo = true))

    // --- Código de equipo ---
    @Test fun codigoConFormatoCorrectoEsValido() = assertNull(Validaciones.validarCodigoEquipo("TR-0001"))
    @Test fun codigoDeTresLetrasEsValido() = assertNull(Validaciones.validarCodigoEquipo("CEL-0002"))
    @Test fun codigoSinNumerosSuficientesEsError() = assertNotNull(Validaciones.validarCodigoEquipo("TR-1"))
    @Test fun codigoEnMinusculasEsError() = assertNotNull(Validaciones.validarCodigoEquipo("tr-0001"))

    // --- Contraseña de un técnico ---
    @Test fun claveVaciaAlCrearEsError() = assertNotNull(Validaciones.validarClaveNueva("", obligatoria = true))
    @Test fun claveVaciaAlEditarSignificaNoCambiarla() = assertNull(Validaciones.validarClaveNueva("", obligatoria = false))
    @Test fun claveCortaEsError() = assertNotNull(Validaciones.validarClaveNueva("abc", obligatoria = false))
    @Test fun claveDeSeisCaracteresEsValida() = assertNull(Validaciones.validarClaveNueva("abc123", obligatoria = true))

    // --- Texto obligatorio ---
    @Test fun textoEnBlancoEsError() = assertEquals("Ingresa la marca", Validaciones.validarTextoObligatorio("  ", "la marca"))
    @Test fun textoConContenidoEsValido() = assertNull(Validaciones.validarTextoObligatorio("ABB", "la marca"))

    // --- Números para editar ---
    @Test fun enteroSeEditaSinDecimales() = assertEquals("1200", Validaciones.decimalParaEditar(1200.0))
    @Test fun decimalSeEditaConComa() = assertEquals("4,8", Validaciones.decimalParaEditar(4.8))
}
