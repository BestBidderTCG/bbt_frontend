package com.gps_g6.bestbiddertcg.feature.profile.session

import com.gps_g6.bestbiddertcg.core.auth.SessionManager
import com.gps_g6.bestbiddertcg.feature.profile.domain.model.Profile
import com.gps_g6.bestbiddertcg.feature.profile.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Gestiona el perfil del usuario autenticado y su caché en memoria.
 *
 * La caché permanece válida durante las renovaciones de tokens,
 * pero se invalida cuando cambia la sesión autenticada.
 */
class ProfileManager(
    private val repository: ProfileRepository,
    private val sessionManager: SessionManager
) {

    private val mutex = Mutex()

    private val _profile = MutableStateFlow<Profile?>(null)
    val profile = _profile.asStateFlow()

    private var cachedSessionGeneration: Long? = null

    /**
     * Obtiene el perfil actual y reutiliza la caché cuando es válida.
     *
     * @param forceRefresh Fuerza la consulta al servidor aunque
     * exista un perfil almacenado para la sesión actual.
     * @return Perfil correspondiente al usuario autenticado.
     */
    suspend fun loadProfile(
        forceRefresh: Boolean = false
    ): Profile = mutex.withLock {

        val currentSession = requireSession()

        if (cachedSessionGeneration != currentSession) {
            clearCache()
        }

        val cachedProfile = _profile.value

        if (!forceRefresh && cachedProfile != null) {
            return@withLock cachedProfile
        }

        val loadedProfile = repository.getCurrentProfile()

        checkSessionUnchanged(currentSession)

        cachedSessionGeneration = currentSession
        _profile.value = loadedProfile

        loadedProfile
    }

    /**
     * Actualiza el perfil en el servidor y publica el resultado.
     *
     * @return Perfil actualizado devuelto por el servidor.
     */
    suspend fun updateProfile(
        username: String? = null,
        description: String? = null,
        avatarNum: Int? = null
    ): Profile = mutex.withLock {

        val currentSession = requireSession()

        require(
            username != null ||
                    description != null ||
                    avatarNum != null
        ) {
            "At least one field must be provided"
        }

        if (cachedSessionGeneration != currentSession) {
            clearCache()
        }

        val updatedProfile = repository.updateProfile(
            username = username,
            description = description,
            avatarNum = avatarNum
        )

        checkSessionUnchanged(currentSession)

        cachedSessionGeneration = currentSession
        _profile.value = updatedProfile

        updatedProfile
    }

    /**
     * Elimina el perfil almacenado en memoria.
     */
    suspend fun clearProfile() = mutex.withLock {
        clearCache()
    }

    /**
     * Comprueba que existe una sesión autenticada.
     *
     * @return Generación de la sesión actual.
     */
    private fun requireSession(): Long {
        check(sessionManager.isAuthenticated()) {
            "No authenticated session"
        }

        return sessionManager.getSessionGeneration()
    }

    /**
     * Impide publicar datos obtenidos para una sesión anterior.
     */
    private fun checkSessionUnchanged(
        expectedSession: Long
    ) {
        if (
            !sessionManager.isAuthenticated() ||
            sessionManager.getSessionGeneration() != expectedSession
        ) {
            clearCache()

            throw IllegalStateException(
                "Authentication session changed"
            )
        }
    }

    /**
     * Invalida los datos compartidos del perfil.
     */
    private fun clearCache() {
        cachedSessionGeneration = null
        _profile.value = null
    }
}
