package cl.oursour.mobile.data.repository

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import cl.oursour.mobile.model.Rol
import cl.oursour.mobile.model.Usuario

// usuario logueado y su token, ApiClient lo lee de aquí
object SesionUsuario {

    var usuario by mutableStateOf<Usuario?>(null)
        private set

    var token: String? = null
        private set

    val esAdministrador: Boolean
        get() = usuario?.rol == Rol.ADMINISTRADOR

    val esInvitado: Boolean
        get() = usuario?.rol == Rol.INVITADO

    val emailActual: String
        get() = usuario?.email ?: "invitado"

    fun iniciar(nuevoUsuario: Usuario, nuevoToken: String) {
        usuario = nuevoUsuario
        token = nuevoToken
    }

    // el invitado no tiene token: ve recetas y productos pero no compra
    fun iniciarComoInvitado() {
        usuario = Usuario("Invitado", "invitado", Rol.INVITADO)
        token = null
    }

    fun cerrar() {
        usuario = null
        token = null
    }
}
