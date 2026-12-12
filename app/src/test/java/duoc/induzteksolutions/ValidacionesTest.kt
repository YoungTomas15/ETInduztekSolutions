package duoc.induzteksolutions

import duoc.induzteksolutions.repository.models.EstadoEquipo
import duoc.induzteksolutions.viewmodels.Validaciones
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

// Las validaciones viven fuera de la UI, por eso se prueban sin emulador.
// Ejecutar: clic derecho sobre la carpeta "test" > Run 'Tests in ...'
class ValidacionesTest {

    // --- Login ---
    @Test fun emailValidoNoTieneError() = assertNull(Validaciones.validarEmail("tecnico@induztek.cl"))
    @Test fun emailVacioEsError() = assertNotNull(Validaciones.validarEmail(""))
    @Test fun emailSinArrobaEsError() = assertNotNull(Validaciones.validarEmail("tecnico.induztek.cl"))
    @Test fun claveVaciaEsError() = assertNotNull(Validaciones.validarClave(""))

    // --- Listas desplegables ---
    @Test fun seleccionVaciaEsError() =
        assertEquals("Selecciona el cliente", Validaciones.validarSeleccion(null, "el cliente"))
    @Test fun seleccionHechaEsValida() = assertNull(Validaciones.validarSeleccion(3L, "el cliente"))

    // --- Estado Bueno / Malo ---
    @Test fun estadoSinElegirEsError() = assertNotNull(Validaciones.validarEstado(null))
    @Test fun estadoBuenoEsValido() = assertNull(Validaciones.validarEstado(EstadoEquipo.BUENO))

    // --- Justificación: obligatoria solo si el equipo está MALO ---
    @Test fun buenoNoPideJustificacion() = assertNull(Validaciones.validarJustificacion(EstadoEquipo.BUENO, ""))
    @Test fun maloSinJustificacionEsError() = assertNotNull(Validaciones.validarJustificacion(EstadoEquipo.MALO, ""))
    @Test fun maloConJustificacionCortaEsError() =
        assertNotNull(Validaciones.validarJustificacion(EstadoEquipo.MALO, "Roto"))
    @Test fun maloConJustificacionEsValido() =
        assertNull(Validaciones.validarJustificacion(EstadoEquipo.MALO, "Aislamiento bajo, requiere secado"))

    // --- Mediciones ---
    @Test fun medicionVaciaObligatoriaEsError() = assertNotNull(Validaciones.validarMedicion("", obligatoria = true))
    @Test fun medicionVaciaOpcionalEsValida() = assertNull(Validaciones.validarMedicion("", obligatoria = false))
    @Test fun medicionConComaEsValida() = assertNull(Validaciones.validarMedicion("1200,5", obligatoria = true))
    @Test fun medicionTextoEsInvalida() = assertNotNull(Validaciones.validarMedicion("abc", obligatoria = false))
    @Test fun medicionGiganteEsInvalida() = assertNotNull(Validaciones.validarMedicion("2000000", obligatoria = true))

    // --- Números ---
    @Test fun convertirDecimalAceptaComaYPunto() {
        assertEquals(12.5, Validaciones.convertirDecimal("12,5")!!, 0.0001)
        assertEquals(12.5, Validaciones.convertirDecimal("12.5")!!, 0.0001)
    }

    @Test fun limpiarDecimalDejaUnSoloSeparador() = assertEquals("12,53", Validaciones.limpiarDecimal("12.5.3"))
    @Test fun limpiarDecimalQuitaLetrasYSignos() = assertEquals("120", Validaciones.limpiarDecimal("-1a2b0"))

    // --- Comparación con la medición anterior (historial) ---
    @Test fun variacionBajaUnCuatroPorCiento() =
        assertEquals(-4.1666, Validaciones.variacionPorcentual(1150.0, 1200.0)!!, 0.001)
    @Test fun variacionSinAnteriorEsNula() = assertNull(Validaciones.variacionPorcentual(10.0, null))
    @Test fun variacionConAnteriorCeroEsNula() = assertNull(Validaciones.variacionPorcentual(10.0, 0.0))
}
