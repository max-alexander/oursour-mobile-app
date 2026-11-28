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

// Al abrir la app: revisa si existe la "marquita" de sesión en la base de datos local
// y descarga el catálogo desde el backend.
class SesionViewModel(application: Application) : AndroidViewModel(application) {

    private val sesionDao = AppDatabase.obtener(application).sesionDao()

    // Pantalla con la que parte la app. Es null mientras se consulta la base de datos.
    var rutaInicial by mutableStateOf<String?>(null)
        private set

    init {
        viewModelScope.launch {
            val sesion = sesionDao.obtener()
            if (sesion != null) {
                // Hay marquita: se recupera el usuario con su token y se entra directo
                val rol = Rol.valueOf(sesion.rol)
                SesionUsuario.iniciar(Usuario(sesion.nombre, sesion.email, rol), sesion.token)
                rutaInicial = if (rol == Rol.ADMINISTRADOR) Routes.ADMIN_PANEL else Routes.HOME
            } else {
                rutaInicial = Routes.BIENVENIDA
            }
        }
        recargarCatalogo()
    }

    // También se usa en el botón "Reintentar" si el backend no respondió
    fun recargarCatalogo() {
        viewModelScope.launch { CatalogoRepository.cargar() }
    }

    // Borra la marquita para que la próxima vez la app pida iniciar sesión
    fun cerrarSesion() {
        SesionUsuario.cerrar()
        viewModelScope.launch {
            sesionDao.borrar()
        }
    }
}
