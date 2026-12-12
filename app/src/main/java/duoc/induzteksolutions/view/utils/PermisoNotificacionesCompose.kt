package duoc.induzteksolutions.view.utils

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import duoc.induzteksolutions.dispositivo.necesitaPedirPermisoNotificaciones
import duoc.induzteksolutions.dispositivo.tienePermisoNotificaciones

/**
 * Devuelve una función que pide el permiso de notificaciones (si hace falta) y después ejecuta la
 * acción. Si el usuario rechaza el permiso la acción se ejecuta igual: solo se pierde el aviso.
 */
@Composable
fun rememberAccionConPermisoDeNotificaciones(): (accion: () -> Unit) -> Unit {
    val contexto = LocalContext.current
    var accionEnEspera by remember { mutableStateOf<(() -> Unit)?>(null) }
    val solicitudDePermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        accionEnEspera?.invoke()
        accionEnEspera = null
    }
    return { accion ->
        if (necesitaPedirPermisoNotificaciones(Build.VERSION.SDK_INT, tienePermisoNotificaciones(contexto))) {
            accionEnEspera = accion
            solicitudDePermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            accion()
        }
    }
}
