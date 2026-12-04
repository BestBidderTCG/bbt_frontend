package com.gps_g6.bestbiddertcg.core.network

import android.content.Context
import android.util.Log
import coil3.ImageLoader
import coil3.intercept.Interceptor
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.ImageResult
import com.gps_g6.bestbiddertcg.BuildConfig
import com.gps_g6.bestbiddertcg.core.auth.EncryptedTokenStorage
import com.gps_g6.bestbiddertcg.core.auth.SessionManager
import com.gps_g6.bestbiddertcg.feature.auth.data.remote.AuthApi
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

object NetworkModule {


    //private const val BASE_URL = "http://10.0.2.2:8080/"
    internal const val BASE_URL = "https://bbt-backend-wzl6.onrender.com/"

    private const val CONNECT_TIMEOUT_SECONDS = 30L
    private const val WRITE_TIMEOUT_SECONDS = 60L
    private const val READ_TIMEOUT_SECONDS = 60L

    private const val CLOUDINARY_PREFIX =
        "https://res.cloudinary.com/ee6azugw/image/upload/"

    private const val IMAGE_WIDTH = 600

    lateinit var sessionManager: SessionManager
        private set

    fun initialize(context: Context) {
        if (::sessionManager.isInitialized) return

        sessionManager = SessionManager(
            tokenStorage = EncryptedTokenStorage(
                context.applicationContext
            )
        )
    }

    private val json = Json {
        ignoreUnknownKeys = true
    }

    private val loggingInterceptor = HttpLoggingInterceptor { message ->
        Log.d("BestBidderHTTP", message)
    }.apply {
        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BASIC
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
    }

    // Independent client: no bearer interceptor or authenticator.
    private val refreshClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .addInterceptor(loggingInterceptor)
            .build()
    }

    private val refreshApi: AuthApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(refreshClient)
            .addConverterFactory(
                json.asConverterFactory(
                    "application/json".toMediaType()
                )
            )
            .build()
            .create(AuthApi::class.java)
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .addInterceptor(AuthInterceptor(sessionManager))
            .authenticator(
                TokenAuthenticator(
                    sessionManager = sessionManager,
                    refreshApi = refreshApi
                )
            )
            .addInterceptor(loggingInterceptor)
            .build()
    }

    // Cliente para imágenes
    private val imageClient: OkHttpClient by lazy {
        val authInterceptor = AuthInterceptor(sessionManager)

        OkHttpClient.Builder()
            .connectTimeout(CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                if (chain.request().url.host.endsWith("cloudinary.com")) {
                    chain.proceed(chain.request())
                } else {
                    authInterceptor.intercept(chain)
                }
            }
            .addInterceptor(loggingInterceptor)
            .build()
    }

    // SSE: la conexión se queda abierta, así que sin timeout de lectura.
    val sseClient: OkHttpClient by lazy {
        okHttpClient.newBuilder()
            .readTimeout(0, TimeUnit.MILLISECONDS)
            .build()
    }

    val sseUrl: String
        get() = "${BASE_URL}api/stream"

    val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(
                json.asConverterFactory(
                    "application/json".toMediaType()
                )
            )
            .build()
    }

    private var cachedImageLoader: ImageLoader? = null

    @Synchronized
    fun imageLoader(context: Context): ImageLoader {
        return cachedImageLoader
            ?: createImageLoader(context).also {
                cachedImageLoader = it
            }
    }

    fun createImageLoader(context: Context): ImageLoader {
        return ImageLoader.Builder(context.applicationContext)
            .components {
                add(CloudinaryResizeInterceptor(IMAGE_WIDTH))
                add(
                    OkHttpNetworkFetcherFactory(
                        callFactory = { imageClient }
                    )
                )
            }
            .build()
    }

    /**
     * Valida la referencia de imagen y devuelve la URL original
     * (sin redimensionar). El tamaño lo gestiona Coil.
     */
    fun resolveImageUrl(image: String?): String? {
        if (image.isNullOrBlank()) return null

        val baseUrl = BASE_URL.trimEnd('/')

        // Imágenes almacenadas en Cloudinary (solo nuestra cuenta)
        if (image.startsWith(CLOUDINARY_PREFIX)) return image

        // Compatibilidad con imágenes locales del backend
        val path = when {
            image.startsWith("/uploads/") -> image

            image.startsWith("$baseUrl/uploads/") ->
                image.removePrefix(baseUrl)

            else -> return null
        }

        val filename = path.removePrefix("/uploads/")

        // Solo se permite un nombre de archivo dentro de /uploads
        val validFilename = Regex("""[A-Za-z0-9_-]+\.[A-Za-z0-9]+""")

        if (!validFilename.matches(filename)) return null

        return baseUrl + path
    }

    private fun cloudinaryResized(url: String, width: Int): String {
        val start = CLOUDINARY_PREFIX.length
        val rest = url.substring(start)

        // Si ya lleva transformación, no la duplicamos
        if (Regex("^(f_|q_|w_|c_)").containsMatchIn(rest)) return url

        return url.substring(0, start) +
                "f_auto,q_auto,c_limit,w_$width/" +
                rest
    }

    /**
     * Pide a Cloudinary una versión reducida de cada imagen que pase
     * por el ImageLoader, sin tocar la URL que guardan los ViewModels.
     */
    private class CloudinaryResizeInterceptor(
        private val width: Int
    ) : Interceptor {
        override suspend fun intercept(chain: Interceptor.Chain): ImageResult {
            val data = chain.request.data
            if (data is String && data.startsWith(CLOUDINARY_PREFIX)) {
                val resized = chain.request.newBuilder()
                    .data(cloudinaryResized(data, width))
                    .build()
                return chain.withRequest(resized).proceed()
            }
            return chain.proceed()
        }
    }
}