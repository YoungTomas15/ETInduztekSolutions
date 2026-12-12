package duoc.induzteksolutions

import duoc.induzteksolutions.dispositivo.necesitaPedirPermisoNotificaciones
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PermisoNotificacionesTest {

    private val android12 = 32
    private val android13 = 33

    @Test fun enAndroid13SinPermisoHayQuePedirlo() =
        assertTrue(necesitaPedirPermisoNotificaciones(android13, permisoConcedido = false))

    @Test fun enAndroid13ConPermisoNoSeVuelveAPedir() =
        assertFalse(necesitaPedirPermisoNotificaciones(android13, permisoConcedido = true))

    @Test fun antesDeAndroid13ElPermisoNoExiste() =
        assertFalse(necesitaPedirPermisoNotificaciones(android12, permisoConcedido = false))
}
