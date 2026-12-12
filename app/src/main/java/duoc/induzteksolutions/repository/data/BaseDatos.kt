package duoc.induzteksolutions.repository.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import duoc.induzteksolutions.repository.models.Cliente
import duoc.induzteksolutions.repository.models.Equipo
import duoc.induzteksolutions.repository.models.Instalacion
import duoc.induzteksolutions.repository.models.Medicion
import duoc.induzteksolutions.repository.models.Revision
import duoc.induzteksolutions.repository.models.Tecnico
import duoc.induzteksolutions.repository.models.Visita

@Database(
    entities = [
        Tecnico::class,
        Cliente::class,
        Instalacion::class,
        Equipo::class,
        Visita::class,
        Revision::class,
        Medicion::class
    ],
    version = 4,
    exportSchema = false
)
abstract class BaseDatos : RoomDatabase() {
    abstract fun tecnicoDao(): TecnicoDao
    abstract fun clienteDao(): ClienteDao
    abstract fun instalacionDao(): InstalacionDao
    abstract fun equipoDao(): EquipoDao
    abstract fun visitaDao(): VisitaDao

    companion object {
        private const val NOMBRE_ARCHIVO = "induztek_database"

        @Volatile
        private var instancia: BaseDatos? = null

        fun obtener(contexto: Context): BaseDatos =
            instancia ?: synchronized(this) {
                instancia ?: crear(contexto).also { instancia = it }
            }

        // Proyecto académico: al subir la versión se borra la base y se vuelven a cargar los datos de ejemplo.
        private fun crear(contexto: Context): BaseDatos =
            Room.databaseBuilder(contexto.applicationContext, BaseDatos::class.java, NOMBRE_ARCHIVO)
                .fallbackToDestructiveMigration()
                .addCallback(DatosDeEjemplo)
                .build()
    }
}

// Se cargan solo al crear la base (o al recrearla por cambio de versión). Si se cargaran en cada
// apertura, un cliente o equipo eliminado por el usuario volvería a aparecer.
private object DatosDeEjemplo : RoomDatabase.Callback() {

    override fun onCreate(db: SupportSQLiteDatabase) = cargar(db)

    override fun onDestructiveMigration(db: SupportSQLiteDatabase) = cargar(db)

    private fun cargar(db: SupportSQLiteDatabase) {
        db.execSQL(
            "INSERT OR IGNORE INTO tecnicos (id, nombre, email, clave) VALUES " +
                "(1, 'Tecnico Demo', 'tecnico@induztek.cl', 'tecnico123'), " +
                "(2, 'Ana Perez', 'ana@induztek.cl', 'ana123')"
        )
        db.execSQL(
            "INSERT OR IGNORE INTO clientes (id, nombre, rut) VALUES " +
                "(1, 'Minera Andes Demo S.A.', '76.111.111-6'), " +
                "(2, 'Agroindustrial Valle Demo Ltda.', '77.222.222-K')"
        )
        db.execSQL(
            "INSERT OR IGNORE INTO instalaciones (id, clienteId, nombre, direccion, latitud, longitud) VALUES " +
                "(1, 1, 'Subestación Principal', 'Camino interior km 12, Antofagasta', -23.65, -70.40), " +
                "(2, 1, 'Planta Chancado', 'Sector industrial s/n, Antofagasta', -23.60, -70.38), " +
                "(3, 2, 'Sala Eléctrica Norte', 'Av. Ficticia 123, Rancagua', -34.17, -70.74)"
        )
        db.execSQL(
            "INSERT OR IGNORE INTO equipos (id, instalacionId, codigo, tipo, marca, modelo) VALUES " +
                "(1, 1, 'TR-0001', 'TRANSFORMADOR', 'Marca A', '500 kVA'), " +
                "(2, 1, 'TR-0002', 'TRANSFORMADOR', 'Marca B', '1000 kVA'), " +
                "(3, 1, 'RP-0001', 'RELE', 'Marca C', 'Sobrecorriente 50/51'), " +
                "(4, 1, 'CE-0001', 'CELDA', 'Marca D', 'Celda MT 15 kV'), " +
                "(5, 2, 'CB-0001', 'CABLE', 'Marca E', 'Cable MT 15 kV'), " +
                "(6, 2, 'TR-0003', 'TRANSFORMADOR', 'Marca A', '750 kVA'), " +
                "(7, 3, 'TR-0004', 'TRANSFORMADOR', 'Marca B', '300 kVA'), " +
                "(8, 3, 'RP-0002', 'RELE', 'Marca C', 'Diferencial 87'), " +
                "(9, 3, 'CB-0002', 'CABLE', 'Marca E', 'Cable BT 1 kV')"
        )
        // Visita de hace 6 meses: permite comparar con la medición anterior y ver el historial.
        db.execSQL(
            "INSERT OR IGNORE INTO visitas (id, instalacionId, tecnico, fechaHora, observaciones, finalizada, sincronizado) " +
                "VALUES (1, 1, 'Tecnico Demo', (strftime('%s','now') - 180 * 86400) * 1000, " +
                "'Visita de referencia (dato ficticio)', 1, 0)"
        )
        db.execSQL(
            "INSERT OR IGNORE INTO revisiones (id, visitaId, equipoId, estado, justificacion, fotoUri) VALUES " +
                "(1, 1, 1, 'BUENO', NULL, NULL), " +
                "(2, 1, 3, 'MALO', 'Tiempo de operación fuera de lo esperado, se recomienda recalibrar', NULL)"
        )
        db.execSQL(
            "INSERT OR IGNORE INTO mediciones (id, revisionId, parametro, valor, unidad) VALUES " +
                "(1, 1, 'AISLAMIENTO', 1200.0, 'MΩ'), " +
                "(2, 1, 'RELACION', 25.0, '–'), " +
                "(3, 1, 'DEVANADOS', 4.8, 'mΩ'), " +
                "(4, 2, 'PICKUP', 5.2, 'A'), " +
                "(5, 2, 'TIEMPO_OPERACION', 480.0, 'ms')"
        )
    }
}
