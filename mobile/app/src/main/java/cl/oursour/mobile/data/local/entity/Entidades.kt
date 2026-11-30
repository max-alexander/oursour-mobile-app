package cl.oursour.mobile.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

// copia local, la contraseña real solo la tiene el backend
@Entity(tableName = "usuarios")
data class UsuarioEntity(
    @PrimaryKey val email: String,
    val nombre: String,
    val password: String
)

// "marquita" de sesión: si existe la fila la app entra directo al home. guarda el token
// siempre id = 1, al cerrar sesión se borra
@Entity(tableName = "sesion")
data class SesionEntity(
    @PrimaryKey val id: Int = 1,
    val email: String,
    val nombre: String,
    val rol: String, // CONSUMIDOR o ADMINISTRADOR
    val token: String
)

@Entity(tableName = "ingredientes_frecuentes")
data class IngredienteFrecuenteEntity(
    @PrimaryKey val ingredienteId: Int,
    val nombre: String,
    val categoria: String
)

@Entity(tableName = "carrito")
data class CarritoItemEntity(
    @PrimaryKey val productoId: Int,
    val nombre: String,
    val precio: Int,
    val cantidad: Int
)

// copia local, el id es el mismo de pedido-service
@Entity(tableName = "pedidos")
data class PedidoEntity(
    @PrimaryKey val id: Int,
    val usuarioEmail: String,
    val fecha: Long,
    val detalle: String, // Ej: "2 x Our Sour Limón;1 x Our Sour Mango"
    val tipoEntrega: String,
    val direccion: String,
    val subtotal: Int,
    val despacho: Int,
    val total: Int,
    val estado: String
)

// esta no es tabla
data class ConteoMetrica(
    val valor: String,
    val total: Int
)
