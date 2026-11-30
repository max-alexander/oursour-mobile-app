package cl.oursour.mobile.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.oursour.mobile.data.local.AppDatabase
import cl.oursour.mobile.data.local.entity.IngredienteFrecuenteEntity
import cl.oursour.mobile.data.repository.CatalogoRepository
import cl.oursour.mobile.model.CategoriaIngrediente
import cl.oursour.mobile.model.Ingrediente
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class DespensaViewModel(application: Application) : AndroidViewModel(application) {

    private val frecuenteDao = AppDatabase.obtener(application).ingredienteFrecuenteDao()

    val frecuentes: Flow<List<IngredienteFrecuenteEntity>> = frecuenteDao.obtenerTodos()

    var busqueda by mutableStateOf("")
        private set

    val seleccionados = mutableStateListOf<Int>()

    fun cambiarBusqueda(texto: String) {
        busqueda = texto
    }

    fun ingredientesPorCategoria(): Map<CategoriaIngrediente, List<Ingrediente>> {
        val filtrados = CatalogoRepository.ingredientes.filter {
            it.nombre.contains(busqueda.trim(), ignoreCase = true)
        }
        return CategoriaIngrediente.entries
            .associateWith { categoria -> filtrados.filter { it.categoria == categoria } }
            .filterValues { it.isNotEmpty() }
    }

    fun alternarSeleccion(ingredienteId: Int) {
        if (seleccionados.contains(ingredienteId)) {
            seleccionados.remove(ingredienteId)
        } else {
            seleccionados.add(ingredienteId)
        }
    }

    fun seleccionarFrecuentes(lista: List<IngredienteFrecuenteEntity>) {
        lista.forEach {
            if (!seleccionados.contains(it.ingredienteId)) seleccionados.add(it.ingredienteId)
        }
    }

    fun limpiarSeleccion() {
        seleccionados.clear()
    }

    fun alternarFrecuente(ingrediente: Ingrediente, esFrecuente: Boolean) {
        viewModelScope.launch {
            if (esFrecuente) {
                frecuenteDao.eliminar(ingrediente.id)
            } else {
                frecuenteDao.insertar(
                    IngredienteFrecuenteEntity(ingrediente.id, ingrediente.nombre, ingrediente.categoria.etiqueta)
                )
            }
        }
    }

    fun eliminarFrecuente(ingredienteId: Int) {
        viewModelScope.launch { frecuenteDao.eliminar(ingredienteId) }
    }

    fun eliminarTodosLosFrecuentes() {
        viewModelScope.launch { frecuenteDao.eliminarTodos() }
    }
}
