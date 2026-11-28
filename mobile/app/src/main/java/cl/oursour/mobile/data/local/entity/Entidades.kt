package cl.oursour.mobile.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

// Cada @Entity es una tabla de la base de datos SQLite local

// Copia local de los usuarios que iniciaron sesión en este dispositivo.
// La contraseña real solo la guarda el backend (cifrada con BCrypt), aquí queda vacía.
// @Entity convierte la clase en la tabla "usuarios"; @PrimaryKey marca la llave primaria (el correo)
@Entity(tableName = "usuarios")
data class UsuarioEntity(
    @PrimaryKey val email: String,
    val nombre: String,
    val password: String
)

// "Marquita" de sesión iniciada: si existe esta fila, la app abre directo en el home.
// Guarda el token JWT para seguir usando el backend sin volver a hacer login.
// Siempre hay como máximo una fila (id = 1); al cerrar sesión se borra.
@Entity(tableName = "sesion")
data class SesionEntity(
    @PrimaryKey val id: Int = 1,
    val email: String,
    val nombre: String,
    val rol: String, // CONSUMIDOR o ADMINISTRADOR
    val token: String
)

// Ingredientes que el usuario guarda como frecuentes para seleccionarlos rápido
@Entity(tableName = "ingredientes_frecuentes")
data class IngredienteFrecuenteEntity(
    @PrimaryKey val ingredienteId: Int,
    val nombre: String,
    val categoria: String
)

// Productos agregados al carro de compras
@Entity(tableName = "carrito")
data class CarritoItemEntity(
    @PrimaryKey val productoId: Int,
    val nombre: String,
    val precio: Int,
    val cantidad: Int
)

// Copia local de los pedidos del usuario (el pedido real se crea en el backend).
// El id es el mismo que entrega pedido-service.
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

// Una fila de las métricas: el valor y cuántas veces aparece (no es una tabla)
data class ConteoMetrica(
    val valor: String,
    val total: Int
)
