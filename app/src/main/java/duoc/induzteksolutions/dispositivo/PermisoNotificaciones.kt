package duoc.induzteksolutions.dispositivo

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

/** Desde Android 13 (API 33) mostrar notificaciones requiere que el usuario conceda el permiso. */
fun necesitaPedirPermisoNotificaciones(versionAndroid: Int, permisoConcedido: Boolean): Boolean =
    versionAndroid >= Build.VERSION_CODES.TIRAMISU && !permisoConcedido

fun tienePermisoNotificaciones(contexto: Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(contexto, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
