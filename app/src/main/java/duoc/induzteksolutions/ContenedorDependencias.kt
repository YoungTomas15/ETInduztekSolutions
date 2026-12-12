package duoc.induzteksolutions

import android.content.Context
import duoc.induzteksolutions.dispositivo.NotificadorSincronizacion
import duoc.induzteksolutions.repository.ClienteRepository
import duoc.induzteksolutions.repository.ClimaRepository
import duoc.induzteksolutions.repository.EquipoRepository
import duoc.induzteksolutions.repository.TecnicoRepository
import duoc.induzteksolutions.repository.VisitaRepository
import duoc.induzteksolutions.repository.data.BaseDatos
import duoc.induzteksolutions.repository.network.RetrofitClient

/** Crea una sola vez cada dependencia de la app y se la entrega a quien la necesite. */
class ContenedorDependencias(contexto: Context) {

    private val baseDatos = BaseDatos.obtener(contexto)

    val clienteRepository = ClienteRepository(baseDatos.clienteDao(), baseDatos.instalacionDao())
    val equipoRepository = EquipoRepository(baseDatos.equipoDao())
    val visitaRepository = VisitaRepository(baseDatos.visitaDao(), clienteRepository, RetrofitClient.api)
    val tecnicoRepository = TecnicoRepository(RetrofitClient.api, baseDatos.tecnicoDao())
    val climaRepository = ClimaRepository(RetrofitClient.clima)
    val notificador = NotificadorSincronizacion(contexto)
}
