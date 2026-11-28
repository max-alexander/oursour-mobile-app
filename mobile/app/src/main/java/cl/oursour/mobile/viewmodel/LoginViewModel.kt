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

    // ESTADOS DE PANTALLA
    var email by mutableStateOf("")
        private set

    var password by mutableStateOf("")
        private set

    // Mensaje de error que se muestra bajo el botón (null = no se muestra nada)
    var mensajeError by mutableStateOf<String?>(null)
        private set

    // true mientras se espera la respuesta del backend
    var cargando by mutableStateOf(false)
        private set

    // El guion bajo indica que es privada: solo el ViewModel la modifica.
    // La pantalla se entera con qué rol se ingresó a través de rolIngresado (asStateFlow).
    private val _rolIngresado = MutableStateFlow<Rol?>(null)
    val rolIngresado = _rolIngresado.asStateFlow()

    // Al crearse el ViewModel se le entrega al repositorio el DAO que sale de la base de datos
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

    // Envía el correo y la contraseña al backend. Si son correctos, el backend responde
    // con el token JWT y el rol del usuario (CONSUMIDOR o ADMINISTRADOR).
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
                    // "Marquita" de sesión en la base de datos local, con el token
                    sesionDao.guardar(SesionEntity(email = respuesta.email, nombre = respuesta.nombre, rol = rol.name, token = respuesta.token))
                    usuarioRepository.guardarCopiaLocal(respuesta)
                    println("MQ login correcto: ${respuesta.email} (${respuesta.rol})")
                    _rolIngresado.value = rol
                }
            } catch (e: Exception) {
                // 401 -> "Credenciales inválidas" (mensaje que envía el backend)
                mensajeError = ApiClient.mensajeDeError(e)
                println("MQ error en login: ${e.message}")
            }
            cargando = false
        }
    }
}
