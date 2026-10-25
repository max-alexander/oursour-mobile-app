package cl.oursour.mobile.retos

import cl.oursour.mobile.util.ReglasDespacho
import org.junit.Assert.assertEquals
import org.junit.Test

// Lógica pura: no necesita Robolectric ni emulador
class RetoX12Test {

    @Test
    fun elMontoMinimoEs30000() {
        assertEquals(30000, ReglasDespacho.MONTO_DESCUENTO)
    }

    @Test
    fun bajoElMontoNoHayDescuento() {
        assertEquals(0, ReglasDespacho.descuento(0))
        assertEquals(0, ReglasDespacho.descuento(29999))
    }

    @Test
    fun desdeElMontoEsUn10PorCiento() {
        assertEquals("Justo en 30000 ya aplica (>=)", 3000, ReglasDespacho.descuento(30000))
        assertEquals(4599, ReglasDespacho.descuento(45990))
    }
}
