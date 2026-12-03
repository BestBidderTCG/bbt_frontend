package com.gps_g6.bestbiddertcg.feature.wallet.session

import com.gps_g6.bestbiddertcg.core.auth.SessionManager
import com.gps_g6.bestbiddertcg.feature.wallet.domain.repository.WalletRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Mantiene el saldo compartido del usuario autenticado.
 *
 * Evita publicar respuestas de sesiones anteriores y protege
 * las actualizaciones locales frente a consultas antiguas.
 */
class WalletBalanceManager(
    private val repository: WalletRepository,
    private val sessionManager: SessionManager
) {
    private val mutex = Mutex()
    private val stateLock = Any()

    private val _balance = MutableStateFlow<Double?>(null)
    val balance = _balance.asStateFlow()

    private var revision = 0L

    /**
     * Consulta el saldo y lo publica si la sesión sigue siendo
     * la misma y no se ha producido una actualización posterior.
     */
    suspend fun refresh() = mutex.withLock {
        val sessionGeneration = sessionManager.getSessionGeneration()

        if (!sessionManager.isAuthenticated()) {
            return@withLock
        }

        val expectedRevision = synchronized(stateLock) {
            revision
        }

        try {
            val amount = repository.getBalance().amount

            synchronized(stateLock) {
                if (
                    sessionManager.isAuthenticated() &&
                    sessionManager.getSessionGeneration() == sessionGeneration &&
                    revision == expectedRevision
                ) {
                    _balance.value = amount
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Se conserva el último saldo conocido.
        }
    }

    /**
     * Publica un saldo confirmado por una operación de cartera.
     */
    fun update(amount: Double) {
        synchronized(stateLock) {
            revision++
            _balance.value = amount
        }
    }

    /**
     * Elimina el saldo almacenado e invalida las consultas pendientes.
     */
    fun clear() {
        synchronized(stateLock) {
            revision++
            _balance.value = null
        }
    }
}
