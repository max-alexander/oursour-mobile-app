package cl.oursour.mobile.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import cl.oursour.mobile.data.local.entity.PedidoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PedidoDao {

    // REPLACE: si el pedido ya estaba guardado (mismo id) se actualiza, por ejemplo su estado
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(pedido: PedidoEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarTodos(pedidos: List<PedidoEntity>)

    @Query("SELECT * FROM pedidos WHERE usuarioEmail = :email ORDER BY fecha DESC")
    fun obtenerPorUsuario(email: String): Flow<List<PedidoEntity>>

    @Query("SELECT * FROM pedidos WHERE id = :id LIMIT 1")
    suspend fun buscarPorId(id: Int): PedidoEntity?
}
