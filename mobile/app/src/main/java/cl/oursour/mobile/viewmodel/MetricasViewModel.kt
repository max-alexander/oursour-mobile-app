package cl.oursour.mobile.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.oursour.mobile.data.local.entity.ConteoMetrica
import cl.oursour.mobile.data.remote.ApiClient
import cl.oursour.mobile.data.remote.ConteoResponse
import cl.oursour.mobile.data.repository.CatalogoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

// Métricas agregadas que calcula el backend (receta-service) con todas las búsquedas de todos los usuarios.
// Solo el ADMINISTRADOR puede consultarlas (el api-gateway lo revisa con el token).
class MetricasViewModel : ViewModel() {

    private val _totalBusquedas = MutableStateFlow(0)
    val totalBusquedas = _totalBusquedas.asStateFlow()

    private val _ingredientesTop = MutableStateFlow<List<ConteoMetrica>>(emptyList())
    val ingredientesTop = _ingredientesTop.asStateFlow()

    private val _recetasTop = MutableStateFlow<List<ConteoMetrica>>(emptyList())
    val recetasTop = _recetasTop.asStateFlow()

    private val _combinacionesTop = MutableStateFlow<List<ConteoMetrica>>(emptyList())
    val combinacionesTop = _combinacionesTop.asStateFlow()

    private val _busquedasPorDia = MutableStateFlow<List<ConteoMetrica>>(emptyList())
    val busquedasPorDia = _busquedasPorDia.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    init {
        cargar()
    }

    // GET /api/recetas/metricas
    fun cargar() {
        viewModelScope.launch {
            try {
                val metricas = ApiClient.api.metricas()
                _totalBusquedas.value = metricas.totalBusquedas
                // El backend envía ids ("1" o "1,10,62"): se cambian por los nombres de los ingredientes
                _ingredientesTop.value = metricas.ingredientes.map { ConteoMetrica(nombresDe(it.valor), it.total) }
                _combinacionesTop.value = metricas.combinaciones.map { ConteoMetrica(nombresDe(it.valor), it.total) }
                _recetasTop.value = metricas.recetas.map { ConteoMetrica(it.valor, it.total) }
                _busquedasPorDia.value = metricas.busquedasPorDia.map { ConteoMetrica(nombreDia(it), it.total) }
                _error.value = null
            } catch (e: Exception) {
                _error.value = ApiClient.mensajeDeError(e)
            }
        }
    }

    // "1,10" -> "Our Sour Limón + Pisco"
    private fun nombresDe(ids: String): String =
        ids.split(",").joinToString(" + ") { id ->
            CatalogoRepository.buscarIngrediente(id.trim().toIntOrNull() ?: -1)?.nombre ?: "Ingrediente $id"
        }

    // "2026-11-28" -> "sáb"
    private fun nombreDia(conteo: ConteoResponse): String =
        LocalDate.parse(conteo.valor).dayOfWeek.getDisplayName(TextStyle.SHORT, Locale("es", "CL"))

    // DELETE /api/recetas/metricas
    fun reiniciarMetricas() {
        viewModelScope.launch {
            try {
                ApiClient.api.reiniciarMetricas()
                cargar()
            } catch (e: Exception) {
                _error.value = ApiClient.mensajeDeError(e)
            }
        }
    }
}
