package cl.oursour.mobile.data.repository

import cl.oursour.mobile.data.local.dao.UsuarioDao
import cl.oursour.mobile.data.local.entity.UsuarioEntity
import cl.oursour.mobile.data.remote.ApiClient
import cl.oursour.mobile.data.remote.AuthResponse
import cl.oursour.mobile.data.remote.LoginRequest
import cl.oursour.mobile.data.remote.RegistroRequest
import kotlinx.coroutines.flow.Flow

// Capa intermedia entre el ViewModel y los datos: el backend (Retrofit) y la base de datos local (DAO).
// Es una clase (el DAO es una interfaz) y recibe el DAO por el constructor (inyección de dependencias).
class UsuarioRepository(private val usuarioDao: UsuarioDao) {

    // ---------- Backend (usuario-service) ----------
    // Si el correo o la contraseña son incorrectos, Retrofit lanza una HttpException (401)

    suspend fun loginEnServidor(email: String, password: String): AuthResponse {
        return ApiClient.api.login(LoginRequest(email, password))
    }

    suspend fun registrarEnServidor(nombre: String, email: String, password: String): AuthResponse {
        return ApiClient.api.registrar(RegistroRequest(nombre, email, password))
    }

    // Guarda una copia local del usuario (sin contraseña: esa solo la tiene el backend cifrada)
    suspend fun guardarCopiaLocal(respuesta: AuthResponse) {
        if (usuarioDao.buscarPorEmail(respuesta.email) == null) {
            usuarioDao.insertar(UsuarioEntity(respuesta.email, respuesta.nombre, ""))
        }
    }

    // ---------- Base de datos local (Room) ----------

    // Flow: los usuarios van saliendo por el "tubito", por eso no lleva suspend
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

    // Si en el DAO el retorno puede ser null (?), aquí también
    suspend fun login(email: String, password: String): UsuarioEntity? {
        return usuarioDao.login(email, password)
    }

    suspend fun buscarPorEmail(email: String): UsuarioEntity? {
        return usuarioDao.buscarPorEmail(email)
    }
}
