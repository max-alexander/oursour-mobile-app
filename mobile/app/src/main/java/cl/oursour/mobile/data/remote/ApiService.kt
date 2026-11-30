package cl.oursour.mobile.data.remote

import cl.oursour.mobile.model.Ingrediente
import cl.oursour.mobile.model.Producto
import cl.oursour.mobile.model.Receta
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// todo pasa por el gateway (8080)
interface ApiService {

    // auth
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("api/auth/registro")
    suspend fun registrar(@Body request: RegistroRequest): AuthResponse

    // catálogo
    @GET("api/catalogo/ingredientes")
    suspend fun listarIngredientes(): List<Ingrediente>

    @POST("api/catalogo/ingredientes")
    suspend fun crearIngrediente(@Body ingrediente: Ingrediente): Ingrediente

    @PUT("api/catalogo/ingredientes/{id}")
    suspend fun actualizarIngrediente(@Path("id") id: Int, @Body ingrediente: Ingrediente): Ingrediente

    @DELETE("api/catalogo/ingredientes/{id}")
    suspend fun eliminarIngrediente(@Path("id") id: Int)

    @GET("api/catalogo/productos")
    suspend fun listarProductos(): List<Producto>

    @POST("api/catalogo/productos")
    suspend fun crearProducto(@Body producto: Producto): Producto

    @PUT("api/catalogo/productos/{id}")
    suspend fun actualizarProducto(@Path("id") id: Int, @Body producto: Producto): Producto

    @DELETE("api/catalogo/productos/{id}")
    suspend fun eliminarProducto(@Path("id") id: Int)

    // recetas
    @GET("api/recetas")
    suspend fun listarRecetas(): List<Receta>

    // esto además suma una receta consultada en las métricas
    @GET("api/recetas/{id}")
    suspend fun verReceta(@Path("id") id: Int): Receta

    @POST("api/recetas/recomendar")
    suspend fun recomendar(@Body request: RecomendarRequest): List<RecetaRecomendadaResponse>

    @POST("api/recetas")
    suspend fun crearReceta(@Body receta: Receta): Receta

    @PUT("api/recetas/{id}")
    suspend fun actualizarReceta(@Path("id") id: Int, @Body receta: Receta): Receta

    @DELETE("api/recetas/{id}")
    suspend fun eliminarReceta(@Path("id") id: Int)

    @GET("api/recetas/metricas")
    suspend fun metricas(): MetricasResponse

    @DELETE("api/recetas/metricas")
    suspend fun reiniciarMetricas()

    // pedidos
    @POST("api/pedidos")
    suspend fun crearPedido(@Body request: PedidoRequest): PedidoResponse

    @GET("api/pedidos/mis-pedidos")
    suspend fun misPedidos(): List<PedidoResponse>
}
