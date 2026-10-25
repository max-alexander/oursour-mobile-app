package cl.oursour.mobile.data.repository

import cl.oursour.mobile.data.local.dao.UsuarioDao
import cl.oursour.mobile.data.local.entity.UsuarioEntity
import kotlinx.coroutines.flow.Flow

// Capa intermedia entre el ViewModel y la base de datos: solo llama a las funciones del DAO.
// Es una clase (el DAO es una interfaz) y recibe el DAO por el constructor (inyección de dependencias).
class UsuarioRepository(private val usuarioDao: UsuarioDao) {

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
