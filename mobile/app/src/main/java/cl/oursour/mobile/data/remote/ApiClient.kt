package cl.oursour.mobile.data.remote

import cl.oursour.mobile.BuildConfig
import cl.oursour.mobile.data.repository.SesionUsuario
import com.google.gson.Gson
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

object ApiClient {

    private val httpClient = OkHttpClient.Builder()
        // agrega el Bearer si hay sesión
        .addInterceptor { chain ->
            val token = SesionUsuario.token
            val peticion = if (token != null) {
                chain.request().newBuilder().header("Authorization", "Bearer $token").build()
            } else {
                chain.request()
            }
            chain.proceed(peticion)
        }
        // en debug se ve en Logcat (filtrar por okhttp)
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY
                else HttpLoggingInterceptor.Level.NONE
            }
        )
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    val api: ApiService = Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL)
        .client(httpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ApiService::class.java)

    fun mensajeDeError(e: Exception): String {
        return when (e) {
            // el backend respondió con error, se lee el {"mensaje"}
            is HttpException -> {
                val cuerpo = e.response()?.errorBody()?.string()
                val mensaje = try {
                    Gson().fromJson(cuerpo, ErrorResponse::class.java)?.mensaje
                } catch (ex: Exception) {
                    null
                }
                mensaje ?: when (e.code()) {
                    401 -> "Debes iniciar sesión nuevamente"
                    403 -> "No tienes permiso para esta acción"
                    else -> "Error del servidor (${e.code()})"
                }
            }
            // sin respuesta: backend apagado, sin internet o IP mala
            is IOException -> "No se pudo conectar con el servidor"
            else -> "Ocurrió un error inesperado"
        }
    }
}
