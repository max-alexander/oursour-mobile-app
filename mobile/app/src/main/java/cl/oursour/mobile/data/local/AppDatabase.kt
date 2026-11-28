package cl.oursour.mobile.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import cl.oursour.mobile.data.local.dao.CarritoDao
import cl.oursour.mobile.data.local.dao.IngredienteFrecuenteDao
import cl.oursour.mobile.data.local.dao.PedidoDao
import cl.oursour.mobile.data.local.dao.SesionDao
import cl.oursour.mobile.data.local.dao.UsuarioDao
import cl.oursour.mobile.data.local.entity.CarritoItemEntity
import cl.oursour.mobile.data.local.entity.IngredienteFrecuenteEntity
import cl.oursour.mobile.data.local.entity.PedidoEntity
import cl.oursour.mobile.data.local.entity.SesionEntity
import cl.oursour.mobile.data.local.entity.UsuarioEntity

@Database(
    entities = [
        UsuarioEntity::class,
        IngredienteFrecuenteEntity::class,
        CarritoItemEntity::class,
        PedidoEntity::class,
        SesionEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun usuarioDao(): UsuarioDao
    abstract fun ingredienteFrecuenteDao(): IngredienteFrecuenteDao
    abstract fun carritoDao(): CarritoDao
    abstract fun pedidoDao(): PedidoDao
    abstract fun sesionDao(): SesionDao

    companion object {
        // Versión 1 -> 2: se agrega la tabla "sesion" sin borrar los datos que ya existían
        private val MIGRACION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `sesion` (`id` INTEGER NOT NULL, `email` TEXT NOT NULL, " +
                        "`nombre` TEXT NOT NULL, `rol` TEXT NOT NULL, PRIMARY KEY(`id`))"
                )
            }
        }

        // Versión 2 -> 3 (conexión al backend):
        // - "sesion" ahora guarda el token JWT: se vuelve a crear (el usuario inicia sesión de nuevo)
        // - "pedidos" usa el id del backend: se vuelve a crear y se llena desde el servidor
        // - las métricas ahora las calcula el backend: se borra "eventos_busqueda"
        private val MIGRACION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DROP TABLE IF EXISTS `sesion`")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `sesion` (`id` INTEGER NOT NULL, `email` TEXT NOT NULL, " +
                        "`nombre` TEXT NOT NULL, `rol` TEXT NOT NULL, `token` TEXT NOT NULL, PRIMARY KEY(`id`))"
                )
                db.execSQL("DROP TABLE IF EXISTS `pedidos`")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `pedidos` (`id` INTEGER NOT NULL, `usuarioEmail` TEXT NOT NULL, " +
                        "`fecha` INTEGER NOT NULL, `detalle` TEXT NOT NULL, `tipoEntrega` TEXT NOT NULL, " +
                        "`direccion` TEXT NOT NULL, `subtotal` INTEGER NOT NULL, `despacho` INTEGER NOT NULL, " +
                        "`total` INTEGER NOT NULL, `estado` TEXT NOT NULL, PRIMARY KEY(`id`))"
                )
                db.execSQL("DROP TABLE IF EXISTS `eventos_busqueda`")
            }
        }

        // Una sola instancia de la base de datos para toda la app (patrón Singleton)
        @Volatile
        private var instancia: AppDatabase? = null

        fun obtener(context: Context): AppDatabase {
            return instancia ?: synchronized(this) {
                val nueva = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "oursour.db"
                ).addMigrations(MIGRACION_1_2, MIGRACION_2_3).build()
                instancia = nueva
                nueva
            }
        }
    }
}
