package cl.oursour.mobile.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import cl.oursour.mobile.data.local.entity.UsuarioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UsuarioDao {

    @Insert
    suspend fun insertar(usuario: UsuarioEntity)

    @Update
    suspend fun actualizar(usuario: UsuarioEntity)

    @Delete
    suspend fun eliminar(usuario: UsuarioEntity)

    // Flow sin suspend, los usuarios van saliendo por el "tubito"
    @Query("SELECT * FROM usuarios ORDER BY nombre")
    fun listar(): Flow<List<UsuarioEntity>>

    @Query(
        """
        SELECT * FROM usuarios
        WHERE email = :email AND password = :password
        LIMIT 1
        """
    )
    suspend fun login(email: String, password: String): UsuarioEntity?

    @Query("SELECT * FROM usuarios WHERE email = :email LIMIT 1")
    suspend fun buscarPorEmail(email: String): UsuarioEntity?
}
