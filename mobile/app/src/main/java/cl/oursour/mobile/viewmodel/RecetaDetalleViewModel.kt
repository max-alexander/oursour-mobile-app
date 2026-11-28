package cl.oursour.mobile.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.oursour.mobile.data.local.AppDatabase
import cl.oursour.mobile.data.remote.ApiClient
import cl.oursour.mobile.data.repository.CatalogoRepository
import cl.oursour.mobile.model.Producto
import cl.oursour.mobile.model.Receta
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class RecetaDetalleViewModel(application: Application) : AndroidViewModel(application) {

    private val frecuenteDao = AppDatabase.obtener(application).ingredienteFrecuenteDao()

    var receta by mutableStateOf<Receta?>(null)
        private set

    // Ingredientes que el usuario tiene disponibles
    var disponibles by mutableStateOf<Set<Int>>(emptySet())
        private set

    private var cargada = false

    fun cargar(recetaId: Int, seleccionados: Set<Int>) {
        if (cargada) return
        cargada = true
        // Primero se muestra la copia que ya se descargó, para que la pantalla aparezca al tiro
        receta = CatalogoRepository.buscarReceta(recetaId)

        viewModelScope.launch {
            // Si no viene una selección (ej: desde un QR), se usan los ingredientes frecuentes (Room)
            disponibles = seleccionados.ifEmpty {
                frecuenteDao.obtenerTodos().first().map { it.ingredienteId }.toSet()
            }
            // GET /api/recetas/{id}: trae la versión más reciente y el backend
            // la cuenta como "receta consultada" para las métricas
            try {
                receta = ApiClient.api.verReceta(recetaId)
            } catch (e: Exception) {
                println("MQ no se pudo consultar la receta: ${ApiClient.mensajeDeError(e)}")
            }
        }
    }

    fun productoAsociado(): Producto? = receta?.let { CatalogoRepository.buscarProducto(it.productoId) }

    fun tieneIngrediente(ingredienteId: Int): Boolean = ingredienteId in disponibles

    fun faltaProductoOurSour(): Boolean {
        val producto = productoAsociado() ?: return false
        return !tieneIngrediente(producto.ingredienteId)
    }
}
