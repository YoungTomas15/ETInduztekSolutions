package duoc.induzteksolutions

import android.app.Application

class InduztekApplication : Application() {

    lateinit var dependencias: ContenedorDependencias
        private set

    override fun onCreate() {
        super.onCreate()
        dependencias = ContenedorDependencias(this)
        dependencias.notificador.crearCanal()
    }
}
