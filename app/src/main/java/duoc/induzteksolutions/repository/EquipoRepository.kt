package duoc.induzteksolutions.repository

import duoc.induzteksolutions.repository.data.EquipoDao
import duoc.induzteksolutions.repository.models.Equipo
import duoc.induzteksolutions.repository.models.EquipoListado
import duoc.induzteksolutions.repository.models.ID_NUEVO
import duoc.induzteksolutions.repository.models.Medicion
import duoc.induzteksolutions.repository.models.RevisionHistorial
import kotlinx.coroutines.flow.Flow

class EquipoRepository(private val equipoDao: EquipoDao) {

    val equipos: Flow<List<EquipoListado>> = equipoDao.observarListado()

    fun observarEquipo(equipoId: Long): Flow<Equipo?> = equipoDao.observarPorId(equipoId)

    fun observarHistorial(equipoId: Long): Flow<List<RevisionHistorial>> = equipoDao.observarHistorial(equipoId)

    fun observarMediciones(equipoId: Long): Flow<List<Medicion>> = equipoDao.observarMediciones(equipoId)

    suspend fun obtenerEquipo(equipoId: Long): Equipo? = equipoDao.obtenerPorId(equipoId)

    suspend fun obtenerEquiposDe(instalacionId: Long): List<Equipo> = equipoDao.obtenerPorInstalacion(instalacionId)

    suspend fun tienePruebasRegistradas(equipoId: Long): Boolean = equipoDao.contarRevisiones(equipoId) > 0

    suspend fun guardarEquipo(equipo: Equipo): ResultadoOperacion<Unit> =
        ejecutarEnBaseDeDatos("Ya existe un equipo con el código ${equipo.codigo}") {
            if (equipo.id == ID_NUEVO) equipoDao.insertar(equipo) else equipoDao.actualizar(equipo)
        }

    suspend fun eliminarEquipo(equipo: Equipo): ResultadoOperacion<Unit> =
        ejecutarEnBaseDeDatos("No se puede eliminar: el equipo tiene pruebas registradas") {
            equipoDao.eliminar(equipo)
        }
}
