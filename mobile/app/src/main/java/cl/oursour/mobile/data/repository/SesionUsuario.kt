package cl.oursour.mobile.data.repository

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import cl.oursour.mobile.model.Rol
import cl.oursour.mobile.model.Usuario

// Guarda en memoria quién está usando la app y su token JWT (entregado por el backend al hacer login).
// ApiClient lee el token para enviarlo en cada petición.
object SesionUsuario {

    var usuario by mutableStateOf<Usuario?>(null)
        private set

    var token: String? = null
        private set

    val esAdministrador: Boolean
        get() = usuario?.rol == Rol.ADMINISTRADOR

    val esInvitado: Boolean
        get() = usuario?.rol == Rol.INVITADO

    // Email con el que se guardan los pedidos en la base de datos local
    val emailActual: String
        get() = usuario?.email ?: "invitado"

    fun iniciar(nuevoUsuario: Usuario, nuevoToken: String) {
        usuario = nuevoUsuario
        token = nuevoToken
    }

    // El invitado no tiene token: puede ver recetas y productos, pero no comprar
    fun iniciarComoInvitado() {
        usuario = Usuario("Invitado", "invitado", Rol.INVITADO)
        token = null
    }

    fun cerrar() {
        usuario = null
        token = null
    }
}
