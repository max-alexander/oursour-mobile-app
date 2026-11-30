package cl.oursour.mobile.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.oursour.mobile.data.local.AppDatabase
import cl.oursour.mobile.data.repository.CatalogoRepository
import cl.oursour.mobile.data.repository.SesionUsuario
import cl.oursour.mobile.model.Rol
import cl.oursour.mobile.model.Usuario
import cl.oursour.mobile.navigation.Routes
import kotlinx.coroutines.launch

// al abrir: revisa la marquita de sesión y baja el catálogo
class SesionViewModel(application: Application) : AndroidViewModel(application) {

    private val sesionDao = AppDatabase.obtener(application).sesionDao()

    // null mientras se consulta la BD
    var rutaInicial by mutableStateOf<String?>(null)
        private set

    init {
        viewModelScope.launch {
            val sesion = sesionDao.obtener()
            if (sesion != null) {
                val rol = Rol.valueOf(sesion.rol)
                SesionUsuario.iniciar(Usuario(sesion.nombre, sesion.email, rol), sesion.token)
                rutaInicial = if (rol == Rol.ADMINISTRADOR) Routes.ADMIN_PANEL else Routes.HOME
            } else {
                rutaInicial = Routes.BIENVENIDA
            }
        }
        recargarCatalogo()
    }

    // también lo usa el botón Reintentar
    fun recargarCatalogo() {
        viewModelScope.launch { CatalogoRepository.cargar() }
    }

    fun cerrarSesion() {
        SesionUsuario.cerrar()
        viewModelScope.launch {
            sesionDao.borrar()
        }
    }
}
