package duoc.induzteksolutions

import duoc.induzteksolutions.repository.models.Medicion
import duoc.induzteksolutions.repository.network.textoMediciones
import org.junit.Assert.assertEquals
import org.junit.Test

/** textoMediciones() arma el texto de mediciones que la app envía al backend con Retrofit. */
class MapeoVisitaTest {

    @Test
    fun medicionesSeConviertenEnTextoParaElServidor() {
        val mediciones = listOf(
            Medicion(revisionId = 1, parametro = "AISLAMIENTO", valor = 1200.0, unidad = "MΩ"),
            Medicion(revisionId = 1, parametro = "RELACION", valor = 25.0, unidad = "–")
        )

        val texto = textoMediciones(mediciones)

        assertEquals("AISLAMIENTO=1200.0 MΩ; RELACION=25.0 –", texto)
    }

    @Test
    fun sinMedicionesElTextoQuedaVacio() {
        assertEquals("", textoMediciones(emptyList()))
    }
}
