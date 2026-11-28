package cl.oursour.mobile.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.oursour.mobile.data.remote.ApiClient
import cl.oursour.mobile.data.repository.CatalogoRepository
import cl.oursour.mobile.model.RecetaRecomendada
import cl.oursour.mobile.model.TipoReceta
import kotlinx.coroutines.launch

class RecetasViewModel : ViewModel() {

    var tipoSeleccionado by mutableStateOf(TipoReceta.COCTEL)
        private set

    var recomendaciones by mutableStateOf<List<RecetaRecomendada>>(emptyList())
        private set

    var cargando by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    // Le pide al backend (motor de recomendación) las recetas compatibles con los ingredientes
    fun cargar(ingredientesSeleccionados: Set<Int>) {
        cargando = true
        error = null
        viewModelScope.launch {
            try {
                recomendaciones = CatalogoRepository.recomendarRecetas(ingredientesSeleccionados)
            } catch (e: Exception) {
                error = ApiClient.mensajeDeError(e)
            }
            cargando = false
        }
    }

    fun cambiarTipo(tipo: TipoReceta) {
        tipoSeleccionado = tipo
    }

    fun recetasDelTipo(): List<RecetaRecomendada> =
        recomendaciones.filter { it.receta.tipo == tipoSeleccionado }
}
