package cl.oursour.mobile.model

// etiqueta = plural (pestañas), singular = una receta
enum class TipoReceta(val etiqueta: String, val singular: String) {
    COCTEL("Cócteles", "Cóctel"),
    MOCKTAIL("Mocktails", "Mocktail")
}

data class RecetaIngrediente(
    val ingredienteId: Int,
    val cantidad: String
)

data class Receta(
    val id: Int,
    val titulo: String,
    val tipo: TipoReceta,
    val descripcion: String,
    val ingredientes: List<RecetaIngrediente>,
    val pasos: List<String>,
    val productoId: Int
)

data class RecetaRecomendada(
    val receta: Receta,
    val porcentaje: Int,
    val faltantes: List<Ingrediente>
)
