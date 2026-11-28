package cl.oursour.mobile.data.local

import cl.oursour.mobile.data.local.entity.PedidoEntity
import cl.oursour.mobile.data.remote.PedidoResponse
import java.time.LocalDateTime
import java.time.ZoneId

// Convierte el pedido que responde el backend (JSON) en la fila que se guarda en Room
object PedidoMapper {

    fun aEntidad(pedido: PedidoResponse): PedidoEntity {
        return PedidoEntity(
            id = pedido.id,
            usuarioEmail = pedido.usuarioEmail,
            fecha = aMilisegundos(pedido.fecha),
            detalle = pedido.items.joinToString(";") { "${it.cantidad} x ${it.nombre}" },
            tipoEntrega = pedido.tipoEntrega,
            direccion = pedido.direccion,
            subtotal = pedido.subtotal,
            despacho = pedido.despacho,
            total = pedido.total,
            estado = pedido.estado
        )
    }

    // "2026-11-28T18:04:34.55" -> milisegundos (así estaba guardada la fecha en Room)
    fun aMilisegundos(fecha: String): Long {
        return try {
            LocalDateTime.parse(fecha).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        } catch (e: Exception) {
            System.currentTimeMillis()
        }
    }
}
