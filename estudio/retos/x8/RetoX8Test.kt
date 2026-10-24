package cl.oursour.mobile.retos

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import cl.oursour.mobile.viewmodel.RegistroViewModel
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RetoX8Test {

    private val app: Application = ApplicationProvider.getApplicationContext()

    // validar() es privada, así que se prueba a través de registrar() y el estado error.
    // El correo va malo a propósito: si el nombre pasa, el error debe ser el del correo.
    private fun errorConNombre(nombre: String): String? {
        val vm = RegistroViewModel(app)
        vm.cambiarNombre(nombre)
        vm.cambiarEmail("correo-sin-arroba")
        vm.registrar {}
        return vm.error
    }

    @Test
    fun nombreDeDosLetrasNoSirve() {
        assertEquals("El nombre debe tener al menos 3 letras", errorConNombre("Al"))
    }

    @Test
    fun losEspaciosNoCuentanComoLetras() {
        assertEquals("El nombre debe tener al menos 3 letras", errorConNombre("  Al  "))
    }

    @Test
    fun nombreVacioSigueMostrandoSuMensaje() {
        assertEquals("Ingresa tu nombre", errorConNombre("   "))
    }

    @Test
    fun nombreDeTresLetrasPasaALaSiguienteValidacion() {
        assertEquals("El correo no tiene un formato válido", errorConNombre("Ana"))
        assertEquals("El correo no tiene un formato válido", errorConNombre(" Ana "))
    }
}
