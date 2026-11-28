package cl.oursour.mobile.data.remote

import cl.oursour.mobile.model.Receta

// Clases que representan el JSON que se envía y se recibe del backend.
// Ingrediente, Producto y Receta (paquete model) tienen los mismos campos que el JSON, así que se usan directo.

// ---------- usuario-service ----------
data class LoginRequest(val email: String, val password: String)

data class RegistroRequest(val nombre: String, val email: String, val password: String)

data class AuthResponse(val token: String, val nombre: String, val email: String, val rol: String)

// ---------- receta-service ----------
data class RecomendarRequest(val ingredientes: List<Int>)

// "faltantes" trae solo los ids; el repositorio los cambia por los ingredientes completos
data class RecetaRecomendadaResponse(val receta: Receta, val porcentaje: Int, val faltantes: List<Int>)

data class ConteoResponse(val valor: String, val total: Int)

data class MetricasResponse(
    val totalBusquedas: Int,
    val busquedasPorDia: List<ConteoResponse>,
    val ingredientes: List<ConteoResponse>,
    val combinaciones: List<ConteoResponse>,
    val recetas: List<ConteoResponse>
)

// ---------- pedido-service ----------
data class ItemRequest(val productoId: Int, val cantidad: Int)

data class PedidoRequest(val items: List<ItemRequest>, val retiroEnTienda: Boolean, val direccion: String)

data class PedidoItemResponse(val productoId: Int, val nombre: String, val precio: Int, val cantidad: Int)

data class PedidoResponse(
    val id: Int,
    val usuarioEmail: String,
    val fecha: String, // "2026-11-28T18:04:34.55"
    val tipoEntrega: String,
    val direccion: String,
    val subtotal: Int,
    val despacho: Int,
    val total: Int,
    val estado: String,
    val items: List<PedidoItemResponse>
)

// Cuerpo de los errores del backend: {"mensaje": "Credenciales inválidas"}
data class ErrorResponse(val mensaje: String?)
