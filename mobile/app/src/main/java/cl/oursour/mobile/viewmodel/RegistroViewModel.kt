package cl.oursour.mobile.viewmodel

import android.app.Application
import android.util.Patterns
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
import kotlinx.coroutines.launch

class RegistroViewModel(application: Application) : AndroidViewModel(application) {

    private val usuarioRepository: UsuarioRepository
    private val sesionDao = AppDatabase.obtener(application).sesionDao()

    var nombre by mutableStateOf("")
        private set

    var email by mutableStateOf("")
        private set

    var password by mutableStateOf("")
        private set

    var confirmarPassword by mutableStateOf("")
        private set

    var error by mutableStateOf<String?>(null)
        private set

    var cargando by mutableStateOf(false)
        private set

    init {
        val usuarioDao = AppDatabase.obtener(application).usuarioDao()
        usuarioRepository = UsuarioRepository(usuarioDao)
    }

    fun cambiarNombre(valor: String) {
        nombre = valor
        error = null
    }

    fun cambiarEmail(valor: String) {
        email = valor.trim()
        error = null
    }

    fun cambiarPassword(valor: String) {
        password = valor
        error = null
    }

    fun cambiarConfirmarPassword(valor: String) {
        confirmarPassword = valor
        error = null
    }

    // Devuelve un mensaje de error o null si el formulario es válido
    // (el backend vuelve a validar lo mismo con @Valid)
    private fun validar(): String? {
        if (nombre.isBlank()) return "Ingresa tu nombre"
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) return "El correo no tiene un formato válido"
        if (password.length < 6) return "La contraseña debe tener al menos 6 caracteres"
        if (password != confirmarPassword) return "Las contraseñas no coinciden"
        return null
    }

    fun registrar(onExito: () -> Unit) {
        val mensaje = validar()
        if (mensaje != null) {
            error = mensaje
            return
        }
        cargando = true

        viewModelScope.launch {
            try {
                // El backend crea la cuenta (contraseña cifrada con BCrypt) y responde con el token JWT.
                // Si el correo ya existe responde 409 con el mensaje "Ya existe una cuenta con ese correo".
                val respuesta = usuarioRepository.registrarEnServidor(nombre.trim(), email.lowercase(), password)
                SesionUsuario.iniciar(Usuario(respuesta.nombre, respuesta.email, Rol.CONSUMIDOR), respuesta.token)
                // "Marquita" de sesión iniciada en la base de datos local
                sesionDao.guardar(SesionEntity(email = respuesta.email, nombre = respuesta.nombre, rol = Rol.CONSUMIDOR.name, token = respuesta.token))
                usuarioRepository.guardarCopiaLocal(respuesta)
                println("MQ usuario almacenado: ${respuesta.email}")
                onExito()
            } catch (e: Exception) {
                println("MQ error al almacenar usuario: ${e.message}")
                error = ApiClient.mensajeDeError(e)
            }
            cargando = false
        }
    }
}
