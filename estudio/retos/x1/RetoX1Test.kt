package cl.oursour.mobile.retos

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import cl.oursour.mobile.viewmodel.LoginViewModel
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RetoX1Test {

    private val app: Application = ApplicationProvider.getApplicationContext()

    @Test
    fun recordarmePartePorDefectoEnFalse() {
        val vm = LoginViewModel(app)
        assertFalse("recordarme debe partir en false", vm.recordarme)
    }

    @Test
    fun cambiarRecordarmeActualizaElEstado() {
        val vm = LoginViewModel(app)
        vm.cambiarRecordarme(true)
        assertTrue("Después de cambiarRecordarme(true), recordarme debe ser true", vm.recordarme)
        vm.cambiarRecordarme(false)
        assertFalse("Después de cambiarRecordarme(false), recordarme debe ser false", vm.recordarme)
    }
}
