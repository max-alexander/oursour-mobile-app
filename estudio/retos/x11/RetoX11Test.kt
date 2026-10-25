package cl.oursour.mobile.retos

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import cl.oursour.mobile.data.local.entity.CarritoItemEntity
import cl.oursour.mobile.viewmodel.CarritoViewModel
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RetoX11Test {

    private val app: Application = ApplicationProvider.getApplicationContext()

    @Test
    fun sumaLasCantidadesDeTodosLosItems() {
        val vm = CarritoViewModel(app)
        val lista = listOf(
            CarritoItemEntity(1, "Our Sour Limón", 7990, 2),
            CarritoItemEntity(2, "Our Sour Maracuyá", 8490, 3)
        )
        assertEquals("2 + 3 unidades", 5, vm.calcularUnidades(lista))
    }

    @Test
    fun carritoVacioTieneCeroUnidades() {
        val vm = CarritoViewModel(app)
        assertEquals(0, vm.calcularUnidades(emptyList()))
    }

    @Test
    fun noSumaElPrecio() {
        val vm = CarritoViewModel(app)
        assertEquals("Se suman cantidades, no precios", 1, vm.calcularUnidades(listOf(CarritoItemEntity(1, "Our Sour Limón", 7990, 1))))
    }
}
