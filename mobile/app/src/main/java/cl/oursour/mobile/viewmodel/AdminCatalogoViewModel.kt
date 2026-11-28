package cl.oursour.mobile.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.oursour.mobile.data.remote.ApiClient
import cl.oursour.mobile.data.repository.CatalogoRepository
import cl.oursour.mobile.model.CategoriaIngrediente
import cl.oursour.mobile.model.Ingrediente
import cl.oursour.mobile.model.Producto
import kotlinx.coroutines.launch

// Gestión del catálogo por el administrador. Los cambios se envían al backend
// (solo el rol ADMINISTRADOR tiene permiso; el api-gateway lo revisa con el token).
class AdminCatalogoViewModel : ViewModel() {

    // 0 = Recetas, 1 = Ingredientes, 2 = Productos
    var pestana by mutableIntStateOf(0)
        private set

    // Mensaje que se muestra en un Snackbar (resultado de la operación o error del backend)
    var mensaje by mutableStateOf<String?>(null)
        private set

    fun cambiarPestana(indice: Int) {
        pestana = indice
    }

    fun mensajeMostrado() {
        mensaje = null
    }

    // Ejecuta una llamada al backend y muestra el resultado en el Snackbar
    private fun enviar(textoExito: String, accion: suspend () -> Unit) {
        viewModelScope.launch {
            mensaje = try {
                accion()
                textoExito
            } catch (e: Exception) {
                ApiClient.mensajeDeError(e)
            }
        }
    }

    // ---------- Recetas ----------
    fun eliminarReceta(id: Int) {
        enviar("Receta eliminada") { CatalogoRepository.eliminarReceta(id) }
    }

    // ---------- Ingredientes ----------
    // Devuelve un error de validación (se muestra en el diálogo) o null si es válido y se envía
    fun guardarIngrediente(id: Int, nombre: String, categoria: CategoriaIngrediente): String? {
        if (nombre.isBlank()) return "El nombre es obligatorio"
        val repetido = CatalogoRepository.ingredientes.any {
            it.nombre.equals(nombre.trim(), ignoreCase = true) && it.id != id
        }
        if (repetido) return "Ya existe un ingrediente con ese nombre"

        val texto = if (id == 0) "Ingrediente creado" else "Ingrediente actualizado"
        enviar(texto) { CatalogoRepository.guardarIngrediente(Ingrediente(id, nombre.trim(), categoria)) }
        return null
    }

    fun eliminarIngrediente(id: Int) {
        val motivo = CatalogoRepository.motivoNoEliminarIngrediente(id)
        if (motivo != null) {
            mensaje = motivo
            return
        }
        enviar("Ingrediente eliminado") { CatalogoRepository.eliminarIngrediente(id) }
    }

    // ---------- Productos ----------
    fun guardarProducto(id: Int, nombre: String, descripcion: String, precioTexto: String, stockTexto: String): String? {
        val precio = precioTexto.toIntOrNull()
        val stock = stockTexto.toIntOrNull()
        if (nombre.isBlank()) return "El nombre es obligatorio"
        if (descripcion.isBlank()) return "La descripción es obligatoria"
        if (precio == null || precio <= 0) return "El precio debe ser un número mayor a 0"
        if (stock == null || stock < 0) return "El stock debe ser un número igual o mayor a 0"

        val existente = CatalogoRepository.buscarProducto(id)
        val texto = if (id == 0) "Producto creado" else "Producto actualizado"

        enviar(texto) {
            // Todo producto también aparece como ingrediente "Producto Our Sour" en la despensa,
            // así que primero se crea (o se actualiza) ese ingrediente con el mismo nombre
            val ingrediente = CatalogoRepository.guardarIngrediente(
                Ingrediente(existente?.ingredienteId ?: 0, nombre.trim(), CategoriaIngrediente.OUR_SOUR)
            )
            CatalogoRepository.guardarProducto(
                Producto(id, nombre.trim(), descripcion.trim(), precio, stock, ingrediente.id)
            )
        }
        return null
    }

    fun eliminarProducto(id: Int) {
        val motivo = CatalogoRepository.motivoNoEliminarProducto(id)
        if (motivo != null) {
            mensaje = motivo
            return
        }
        enviar("Producto eliminado") { CatalogoRepository.eliminarProducto(id) }
    }
}
