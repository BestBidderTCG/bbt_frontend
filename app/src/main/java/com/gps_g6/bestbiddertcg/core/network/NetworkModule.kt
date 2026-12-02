package com.gps_g6.bestbiddertcg.core.network

import android.content.Context
import android.util.Log
import coil3.ImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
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

    private const val BASE_URL = "http://192.168.1.117:8080/"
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
                add(
                    OkHttpNetworkFetcherFactory(
                        callFactory = { okHttpClient }
                    )
                )
            }
            .build()
    }

    fun resolveImageUrl(image: String?): String? {
        if (image.isNullOrBlank()) return null

        val baseUrl = BASE_URL.trimEnd('/')

        // Imágenes almacenadas en Cloudinary
        val cloudinaryPrefix =
            "https://res.cloudinary.com/ee6azugw/image/upload/"

        if (image.startsWith(cloudinaryPrefix)) {
            return image
        }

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

}
