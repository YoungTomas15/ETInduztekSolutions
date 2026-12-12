package duoc.induzteksolutions.dispositivo

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

class NotificadorSincronizacion(private val contexto: Context) {

    private val administrador = NotificationManagerCompat.from(contexto)

    fun crearCanal() {
        val canal = NotificationChannelCompat.Builder(ID_CANAL, NotificationManagerCompat.IMPORTANCE_DEFAULT)
            .setName("Sincronización de protocolos")
            .setDescription("Avisa si un protocolo se envió al servidor o si el envío falló")
            .build()
        administrador.createNotificationChannel(canal)
    }

    fun avisarProtocoloEnviado(numeroProtocolo: Long, registroEnServidor: Long?) = mostrar(
        numeroProtocolo,
        titulo = "Protocolo N° $numeroProtocolo sincronizado",
        texto = "Quedó guardado en el servidor como registro N° $registroEnServidor"
    )

    fun avisarEnvioFallido(numeroProtocolo: Long, motivo: String) = mostrar(
        numeroProtocolo,
        titulo = "No se pudo sincronizar el protocolo N° $numeroProtocolo",
        texto = "$motivo. Sigue guardado en el teléfono."
    )

    // El permiso se revisa justo antes de notificar: el usuario pudo quitarlo desde Ajustes.
    @SuppressLint("MissingPermission")
    private fun mostrar(numeroProtocolo: Long, titulo: String, texto: String) {
        if (!tienePermisoNotificaciones(contexto) || !administrador.areNotificationsEnabled()) return

        val notificacion = NotificationCompat.Builder(contexto, ID_CANAL)
            .setSmallIcon(android.R.drawable.stat_sys_upload_done)
            .setContentTitle(titulo)
            .setContentText(texto)
            .setContentIntent(abrirLaApp())
            .setAutoCancel(true)
            .build()
        administrador.notify(numeroProtocolo.toInt(), notificacion)
    }

    private fun abrirLaApp(): PendingIntent? {
        val intentDeInicio = contexto.packageManager.getLaunchIntentForPackage(contexto.packageName) ?: return null
        return PendingIntent.getActivity(contexto, 0, intentDeInicio, PendingIntent.FLAG_IMMUTABLE)
    }

    private companion object {
        const val ID_CANAL = "sincronizacion"
    }
}
