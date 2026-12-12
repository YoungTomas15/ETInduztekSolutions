package duoc.induzteksolutions

import duoc.induzteksolutions.repository.models.Medicion
import duoc.induzteksolutions.repository.models.RevisionHistorial
import duoc.induzteksolutions.repository.models.Visita
import duoc.induzteksolutions.repository.models.puedeSincronizarse
import duoc.induzteksolutions.viewmodels.compararConLaPruebaAnterior
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HistorialEquipoTest {

    private fun prueba(id: Long) =
        RevisionHistorial(id = id, visitaId = id, fechaHora = id, tecnico = "Ana", estado = "BUENO", justificacion = null, fotoUri = null)

    private fun aislamiento(revisionId: Long, valor: Double) =
        Medicion(revisionId = revisionId, parametro = "AISLAMIENTO", valor = valor, unidad = "MΩ")

    @Test
    fun cadaMedicionSeComparaConLaPruebaAnterior() {
        val pruebasDeLaMasNuevaALaMasAntigua = listOf(prueba(2), prueba(1))
        val mediciones = listOf(aislamiento(2, 1150.0), aislamiento(1, 1200.0))

        val historial = compararConLaPruebaAnterior(pruebasDeLaMasNuevaALaMasAntigua, mediciones)

        val medicionMasNueva = historial.first().mediciones.single()
        assertEquals(1200.0, medicionMasNueva.anterior!!, 0.0)
        assertEquals(-4.1666, medicionMasNueva.variacionPorcentual!!, 0.001)
    }

    @Test
    fun laPrimeraPruebaNoTieneConQueCompararse() {
        val historial = compararConLaPruebaAnterior(listOf(prueba(1)), listOf(aislamiento(1, 1200.0)))

        assertNull(historial.single().mediciones.single().anterior)
    }

    @Test
    fun soloUnaVisitaFinalizadaYPendienteSePuedeSincronizar() {
        val visita = Visita(id = 1, instalacionId = 1, tecnico = "Ana", fechaHora = 0, observaciones = "")

        assertFalse(visita.puedeSincronizarse)
        assertTrue(visita.copy(finalizada = true).puedeSincronizarse)
        assertFalse(visita.copy(finalizada = true, sincronizado = true).puedeSincronizarse)
    }
}
