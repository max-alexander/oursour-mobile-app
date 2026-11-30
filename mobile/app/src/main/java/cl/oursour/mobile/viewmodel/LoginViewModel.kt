package cl.oursour.mobile.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.oursour.mobile.data.local.AppDatabase
import cl.oursour.mobile.data.local.entity.SesionEntity
import cl.oursour.mobile.data.remote.ApiClient
import cl.oursour.mobile.data.repository.SesionUsuario
import cl.oursour.mobile.data.repository.UsuarioRepository
import cl.oursour.mobile.model.Rol
import cl.oursour.mobile.model.Usuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val usuarioRepository: UsuarioRepository
    private val sesionDao = AppDatabase.obtener(application).sesionDao()

    var email by mutableStateOf("")
        private set

    var password by mutableStateOf("")
        private set

    // null = no se muestra
    var mensajeError by mutableStateOf<String?>(null)
        private set

    var cargando by mutableStateOf(false)
        private set

    // con guion bajo = privada, solo la cambia el ViewModel
    private val _rolIngresado = MutableStateFlow<Rol?>(null)
    val rolIngresado = _rolIngresado.asStateFlow()

    init {
        val usuarioDao = AppDatabase.obtener(application).usuarioDao()
        usuarioRepository = UsuarioRepository(usuarioDao)
    }

    fun cambiarEmail(nuevoEmail: String) {
        email = nuevoEmail.trim()
        mensajeError = null
    }

    fun cambiarPassword(nuevaPassword: String) {
        password = nuevaPassword
        mensajeError = null
    }

    // si están bien el backend devuelve el token y el rol
    fun login(modoAdmin: Boolean) {
        if (email.isBlank() || password.isBlank()) {
            mensajeError = "Ingresa tu correo y contraseña"
            return
        }
        cargando = true

        viewModelScope.launch {
            try {
                val respuesta = usuarioRepository.loginEnServidor(email.lowercase(), password)
                val rol = Rol.valueOf(respuesta.rol)

                if (modoAdmin && rol != Rol.ADMINISTRADOR) {
                    mensajeError = "Esta cuenta no es de administrador"
                } else {
                    SesionUsuario.iniciar(Usuario(respuesta.nombre, respuesta.email, rol), respuesta.token)
                    // marquita de sesión con el token
                    sesionDao.guardar(SesionEntity(email = respuesta.email, nombre = respuesta.nombre, rol = rol.name, token = respuesta.token))
                    usuarioRepository.guardarCopiaLocal(respuesta)
                    println("MQ login correcto: ${respuesta.email} (${respuesta.rol})")
                    _rolIngresado.value = rol
                }
            } catch (e: Exception) {
                // 401 -> "Credenciales inválidas"
                mensajeError = ApiClient.mensajeDeError(e)
                println("MQ error en login: ${e.message}")
            }
            cargando = false
        }
    }
}
