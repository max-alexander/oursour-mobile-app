package cl.oursour.mobile.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.oursour.mobile.data.local.AppDatabase
import cl.oursour.mobile.data.local.PedidoMapper
import cl.oursour.mobile.data.local.entity.PedidoEntity
import cl.oursour.mobile.data.remote.ApiClient
import cl.oursour.mobile.data.repository.SesionUsuario
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

// La pantalla lee los pedidos desde Room (Flow). Al abrirla se descargan del backend
// y se guardan en Room, así la lista se actualiza sola y también funciona sin conexión.
class PedidosViewModel(application: Application) : AndroidViewModel(application) {

    private val pedidoDao = AppDatabase.obtener(application).pedidoDao()

    // Solo los pedidos del usuario que inició sesión
    val pedidos: Flow<List<PedidoEntity>> = pedidoDao.obtenerPorUsuario(SesionUsuario.emailActual)

    var pedido by mutableStateOf<PedidoEntity?>(null)
        private set

    init {
        sincronizar()
    }

    // GET /api/pedidos/mis-pedidos -> se guardan (o actualizan) en Room
    fun sincronizar() {
        if (SesionUsuario.token == null) return // el invitado no tiene pedidos en el backend
        viewModelScope.launch {
            try {
                val remotos = ApiClient.api.misPedidos()
                pedidoDao.guardarTodos(remotos.map { PedidoMapper.aEntidad(it) })
            } catch (e: Exception) {
                println("MQ sin conexión, se muestran los pedidos guardados: ${ApiClient.mensajeDeError(e)}")
            }
        }
    }

    fun cargarPedido(id: Int) {
        viewModelScope.launch { pedido = pedidoDao.buscarPorId(id) }
    }
}
