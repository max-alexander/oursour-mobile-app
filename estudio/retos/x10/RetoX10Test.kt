package cl.oursour.mobile.retos

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import cl.oursour.mobile.viewmodel.EscanerQrViewModel
import cl.oursour.mobile.viewmodel.ResultadoQr
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RetoX10Test {

    private val app: Application = ApplicationProvider.getApplicationContext()

    @Test
    fun codigoCatalogoAbreElCatalogo() {
        val vm = EscanerQrViewModel(app)
        val resultado = vm.procesarCodigo("OURSOUR:CATALOGO:0")
        assertTrue("OURSOUR:CATALOGO:0 debe devolver ResultadoQr.AbrirCatalogo, pero devolvió $resultado",
            resultado is ResultadoQr.AbrirCatalogo)
        assertTrue("ultimoResultado también debe quedar en AbrirCatalogo", vm.ultimoResultado is ResultadoQr.AbrirCatalogo)
    }

    @Test
    fun catalogoSinIdNoSeReconoce() {
        val vm = EscanerQrViewModel(app)
        val resultado = vm.procesarCodigo("OURSOUR:CATALOGO")
        assertTrue("Sin el ':0' el código no tiene 3 partes y debe ser NoReconocido", resultado is ResultadoQr.NoReconocido)
    }

    @Test
    fun losCodigosAnterioresSiguenFuncionando() {
        val vm = EscanerQrViewModel(app)
        assertEquals(ResultadoQr.AbrirProducto(1), vm.procesarCodigo("OURSOUR:PRODUCTO:1"))
        assertTrue(vm.procesarCodigo("OURSOUR:OTRO:1") is ResultadoQr.NoReconocido)
    }
}
