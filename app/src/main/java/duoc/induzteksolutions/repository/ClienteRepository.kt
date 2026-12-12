package duoc.induzteksolutions.repository

import duoc.induzteksolutions.repository.data.ClienteDao
import duoc.induzteksolutions.repository.data.InstalacionDao
import duoc.induzteksolutions.repository.models.Cliente
import duoc.induzteksolutions.repository.models.ClienteConInstalaciones
import duoc.induzteksolutions.repository.models.ID_NUEVO
import duoc.induzteksolutions.repository.models.Instalacion
import kotlinx.coroutines.flow.Flow

class ClienteRepository(
    private val clienteDao: ClienteDao,
    private val instalacionDao: InstalacionDao
) {
    val clientes: Flow<List<Cliente>> = clienteDao.observarTodos()

    val clientesConInstalaciones: Flow<List<ClienteConInstalaciones>> = clienteDao.observarConInstalaciones()

    suspend fun obtenerCliente(clienteId: Long): Cliente? = clienteDao.obtenerPorId(clienteId)

    suspend fun obtenerInstalacion(instalacionId: Long): Instalacion? = instalacionDao.obtenerPorId(instalacionId)

    suspend fun obtenerInstalacionesDe(clienteId: Long): List<Instalacion> = instalacionDao.obtenerPorCliente(clienteId)

    suspend fun guardarCliente(cliente: Cliente): ResultadoOperacion<Unit> =
        ejecutarEnBaseDeDatos("No se pudo guardar el cliente") {
            if (cliente.id == ID_NUEVO) clienteDao.insertar(cliente) else clienteDao.actualizar(cliente)
        }

    suspend fun eliminarCliente(cliente: Cliente): ResultadoOperacion<Unit> =
        ejecutarEnBaseDeDatos("No se puede eliminar: el cliente tiene instalaciones registradas") {
            clienteDao.eliminar(cliente)
        }

    suspend fun guardarInstalacion(instalacion: Instalacion): ResultadoOperacion<Unit> =
        ejecutarEnBaseDeDatos("No se pudo guardar la instalación") {
            if (instalacion.id == ID_NUEVO) instalacionDao.insertar(instalacion) else instalacionDao.actualizar(instalacion)
        }

    suspend fun eliminarInstalacion(instalacion: Instalacion): ResultadoOperacion<Unit> =
        ejecutarEnBaseDeDatos("No se puede eliminar: la instalación tiene equipos o visitas registradas") {
            instalacionDao.eliminar(instalacion)
        }
}
