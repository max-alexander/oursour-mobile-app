package cl.oursour.mobile.data.repository

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import cl.oursour.mobile.data.remote.ApiClient
import cl.oursour.mobile.data.remote.RecomendarRequest
import cl.oursour.mobile.model.Ingrediente
import cl.oursour.mobile.model.Producto
import cl.oursour.mobile.model.Receta
import cl.oursour.mobile.model.RecetaRecomendada

// Catálogo de ingredientes, productos y recetas que viene del backend (Retrofit).
// Se guarda en listas "mutableStateListOf" para que las pantallas se actualicen solas
// cuando llegan los datos o cuando el administrador crea, edita o elimina algo.
object CatalogoRepository {

    private val api = ApiClient.api

    val ingredientes = mutableStateListOf<Ingrediente>()
    val productos = mutableStateListOf<Producto>()
    val recetas = mutableStateListOf<Receta>()

    // Mensaje si no se pudo descargar el catálogo (ej: backend apagado)
    var error by mutableStateOf<String?>(null)
        private set

    // ---------- Descarga desde el backend ----------

    suspend fun cargar() {
        try {
            val nuevosIngredientes = api.listarIngredientes()
            val nuevosProductos = api.listarProductos()
            val nuevasRecetas = api.listarRecetas()
            ingredientes.clear()
            ingredientes.addAll(nuevosIngredientes)
            productos.clear()
            productos.addAll(nuevosProductos)
            recetas.clear()
            recetas.addAll(nuevasRecetas)
            error = null
        } catch (e: Exception) {
            error = ApiClient.mensajeDeError(e)
        }
    }

    // ---------- Consultas (sobre lo que ya se descargó) ----------

    fun buscarIngrediente(id: Int): Ingrediente? = ingredientes.find { it.id == id }

    fun buscarProducto(id: Int): Producto? = productos.find { it.id == id }

    fun buscarReceta(id: Int): Receta? = recetas.find { it.id == id }

    fun recetasConProducto(productoId: Int): List<Receta> =
        recetas.filter { it.productoId == productoId }

    // ---------- Motor de sugerencia de recetas ----------
    // El cálculo lo hace el backend (receta-service). Aquí solo se cambian los ids
    // de los ingredientes faltantes por los ingredientes completos para mostrarlos.
    suspend fun recomendarRecetas(seleccionados: Set<Int>): List<RecetaRecomendada> {
        val respuesta = api.recomendar(RecomendarRequest(seleccionados.toList()))
        return respuesta.map { item ->
            RecetaRecomendada(item.receta, item.porcentaje, item.faltantes.mapNotNull { buscarIngrediente(it) })
        }
    }

    // ---------- Gestión del catálogo (administrador) ----------
    // id = 0 significa "nuevo": se crea con POST; si no, se actualiza con PUT.
    // Después se reemplaza el elemento en la lista para que la pantalla se actualice.

    suspend fun guardarIngrediente(ingrediente: Ingrediente): Ingrediente {
        val guardado = if (ingrediente.id == 0) api.crearIngrediente(ingrediente)
        else api.actualizarIngrediente(ingrediente.id, ingrediente)
        reemplazar(ingredientes, guardado) { it.id == guardado.id }
        return guardado
    }

    suspend fun eliminarIngrediente(id: Int) {
        api.eliminarIngrediente(id)
        ingredientes.removeAll { it.id == id }
    }

    suspend fun guardarProducto(producto: Producto): Producto {
        val guardado = if (producto.id == 0) api.crearProducto(producto)
        else api.actualizarProducto(producto.id, producto)
        reemplazar(productos, guardado) { it.id == guardado.id }
        return guardado
    }

    suspend fun eliminarProducto(id: Int) {
        api.eliminarProducto(id)
        productos.removeAll { it.id == id }
    }

    suspend fun guardarReceta(receta: Receta): Receta {
        val guardada = if (receta.id == 0) api.crearReceta(receta)
        else api.actualizarReceta(receta.id, receta)
        reemplazar(recetas, guardada) { it.id == guardada.id }
        return guardada
    }

    suspend fun eliminarReceta(id: Int) {
        api.eliminarReceta(id)
        recetas.removeAll { it.id == id }
    }

    // Validaciones antes de eliminar (devuelven el motivo, o null si se puede)
    fun motivoNoEliminarIngrediente(id: Int): String? {
        val usos = recetas.count { receta -> receta.ingredientes.any { it.ingredienteId == id } }
        if (usos > 0) return "No se puede eliminar: se usa en $usos receta(s)"
        if (productos.any { it.ingredienteId == id }) return "No se puede eliminar: está asociado a un producto"
        return null
    }

    fun motivoNoEliminarProducto(id: Int): String? {
        val usos = recetas.count { it.productoId == id }
        return if (usos > 0) "No se puede eliminar: está asociado a $usos receta(s)" else null
    }

    // Si el elemento ya estaba en la lista lo reemplaza; si es nuevo lo agrega al final
    private fun <T> reemplazar(lista: MutableList<T>, elemento: T, esElMismo: (T) -> Boolean) {
        val indice = lista.indexOfFirst(esElMismo)
        if (indice >= 0) lista[indice] = elemento else lista.add(elemento)
    }
}
