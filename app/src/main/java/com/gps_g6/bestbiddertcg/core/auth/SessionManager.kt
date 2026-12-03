package com.gps_g6.bestbiddertcg.core.auth

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class SessionManager(
    private val tokenStorage: TokenStorage
) : AccessTokenProvider {

    private val _session = MutableStateFlow<SessionTokens?>(null)

    val session = _session.asStateFlow()
    private var sessionGeneration = 0L

    // Identifica la sesión autenticada actual.
    // Se mantiene durante las renovaciones de tokens y cambia cuando se inicia,
    // restaura o elimina una sesión.
    @Synchronized
    fun getSessionGeneration(): Long = sessionGeneration

    override fun getAccessToken(): String? {
        return _session.value?.accessToken
    }

    fun getRefreshToken(): String? {
        return _session.value?.refreshToken
    }

    @Synchronized
    fun saveSession(
        accessToken: String,
        refreshToken: String
    ) {
        require(accessToken.isNotBlank()) {
            "Access token cannot be empty"
        }

        require(refreshToken.isNotBlank()) {
            "Refresh token cannot be empty"
        }

        val tokens = SessionTokens(
            accessToken = accessToken,
            refreshToken = refreshToken
        )

        // Persist before publishing the authenticated session.
        tokenStorage.saveTokens(tokens)

        _session.value = tokens
        sessionGeneration++
    }

    @Synchronized
    fun saveSessionIfRefreshTokenMatches(
        expectedRefreshToken: String,
        accessToken: String,
        refreshToken: String
    ): Boolean {
        if (_session.value?.refreshToken != expectedRefreshToken) {
            return false
        }

        require(accessToken.isNotBlank()) {
            "Access token cannot be empty"
        }

        require(refreshToken.isNotBlank()) {
            "Refresh token cannot be empty"
        }

        val tokens = SessionTokens(
            accessToken = accessToken,
            refreshToken = refreshToken
        )

        tokenStorage.saveTokens(tokens)
        _session.value = tokens

        return true
    }

    @Synchronized
    fun restoreSession(): Boolean {
        val tokens = tokenStorage.getTokens()

        if (
            tokens == null ||
            tokens.accessToken.isBlank() ||
            tokens.refreshToken.isBlank()
        ) {
            _session.value = null
            sessionGeneration++
            return false
        }

        _session.value = tokens
        sessionGeneration++
        return true
    }

    fun isAuthenticated(): Boolean {
        return getAccessToken() != null
    }

    @Synchronized
    fun clearSession() {
        tokenStorage.clearTokens()
        _session.value = null
        sessionGeneration++
    }
}
