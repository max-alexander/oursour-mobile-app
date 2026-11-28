package cl.oursour.mobile

import cl.oursour.mobile.data.local.PedidoMapper
import cl.oursour.mobile.data.remote.PedidoItemResponse
import cl.oursour.mobile.data.remote.PedidoResponse
import cl.oursour.mobile.util.ReglasDespacho
import cl.oursour.mobile.util.formatearPrecio
import org.junit.Assert.assertEquals
import org.junit.Test

// Pruebas unitarias de la lógica de la app que no depende de Android.
// El motor de recomendación ahora está en el backend y se prueba en receta-service (MotorRecomendacionTest).
class ReglasAppTest {

    @Test
    fun despachoGratisSobreElMontoMinimo() {
        assertEquals(ReglasDespacho.COSTO_DESPACHO, ReglasDespacho.calcular(20000, esRetiroEnTienda = false))
        assertEquals(0, ReglasDespacho.calcular(50000, esRetiroEnTienda = false))
        assertEquals(0, ReglasDespacho.calcular(20000, esRetiroEnTienda = true))
    }

    @Test
    fun formateaPreciosEnPesosChilenos() {
        assertEquals("$12.990", formatearPrecio(12990))
    }

    @Test
    fun convierteElPedidoDelBackendEnFilaDeRoom() {
        val respuesta = PedidoResponse(
            id = 7, usuarioEmail = "ana@mail.cl", fecha = "2026-11-28T18:04:34.55",
            tipoEntrega = "Despacho a domicilio", direccion = "Av. Siempre Viva 123",
            subtotal = 23970, despacho = 3990, total = 27960, estado = "Solicitado",
            items = listOf(
                PedidoItemResponse(1, "Our Sour Limón", 7990, 2),
                PedidoItemResponse(5, "Our Sour Mojito", 7990, 1)
            )
        )

        val entidad = PedidoMapper.aEntidad(respuesta)

        assertEquals(7, entidad.id)
        assertEquals("2 x Our Sour Limón;1 x Our Sour Mojito", entidad.detalle)
        assertEquals(27960, entidad.total)
    }
}
