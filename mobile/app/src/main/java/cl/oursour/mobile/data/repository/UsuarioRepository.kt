package cl.oursour.mobile.data.repository

import cl.oursour.mobile.data.local.dao.UsuarioDao
import cl.oursour.mobile.data.local.entity.UsuarioEntity
import cl.oursour.mobile.data.remote.ApiClient
import cl.oursour.mobile.data.remote.AuthResponse
import cl.oursour.mobile.data.remote.LoginRequest
import cl.oursour.mobile.data.remote.RegistroRequest
import kotlinx.coroutines.flow.Flow

class UsuarioRepository(private val usuarioDao: UsuarioDao) {

    // credenciales malas -> HttpException 401

    suspend fun loginEnServidor(email: String, password: String): AuthResponse {
        return ApiClient.api.login(LoginRequest(email, password))
    }

    suspend fun registrarEnServidor(nombre: String, email: String, password: String): AuthResponse {
        return ApiClient.api.registrar(RegistroRequest(nombre, email, password))
    }

    // copia local sin contraseña
    suspend fun guardarCopiaLocal(respuesta: AuthResponse) {
        if (usuarioDao.buscarPorEmail(respuesta.email) == null) {
            usuarioDao.insertar(UsuarioEntity(respuesta.email, respuesta.nombre, ""))
        }
    }

    val usuarios: Flow<List<UsuarioEntity>> = usuarioDao.listar()

    suspend fun insertar(usuario: UsuarioEntity) {
        usuarioDao.insertar(usuario)
    }

    suspend fun actualizar(usuario: UsuarioEntity) {
        usuarioDao.actualizar(usuario)
    }

    suspend fun eliminar(usuario: UsuarioEntity) {
        usuarioDao.eliminar(usuario)
    }

    suspend fun login(email: String, password: String): UsuarioEntity? {
        return usuarioDao.login(email, password)
    }

    suspend fun buscarPorEmail(email: String): UsuarioEntity? {
        return usuarioDao.buscarPorEmail(email)
    }
}
