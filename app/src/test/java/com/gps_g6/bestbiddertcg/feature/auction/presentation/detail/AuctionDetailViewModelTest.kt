package com.gps_g6.bestbiddertcg.feature.auction.presentation.detail

import com.gps_g6.bestbiddertcg.core.auth.SessionManager
import com.gps_g6.bestbiddertcg.core.auth.SessionTokens
import com.gps_g6.bestbiddertcg.core.auth.TokenStorage
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.Auction
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionActivity
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionDetail
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionSort
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionStatus
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionSummary
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.Bid
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.BidHistoryItem
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.CreateAuction
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.NotificationMode
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.UpdateAuction
import com.gps_g6.bestbiddertcg.feature.auction.domain.repository.AuctionRepository
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.BoostAuctionUseCase
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.GetAuctionBidHistoryUseCase
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.GetAuctionDetailUseCase
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.GetBoostBalanceUseCase
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.ManageFavoriteAuctionUseCase
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCategory
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCollection
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCondition
import com.gps_g6.bestbiddertcg.feature.profile.domain.model.AccountDeletionCheck
import com.gps_g6.bestbiddertcg.feature.profile.domain.model.AccountDeletionStatus
import com.gps_g6.bestbiddertcg.feature.profile.domain.model.Profile
import com.gps_g6.bestbiddertcg.feature.profile.domain.repository.ProfileRepository
import com.gps_g6.bestbiddertcg.feature.profile.session.ProfileManager
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Tests de la recarga del detalle. Cubren el fallo de "tras editar se ven
 * los datos viejos": una recarga normal se descartaba si había una petición
 * en vuelo, y esa petición traía datos anteriores al cambio.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class AuctionDetailViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private lateinit var repository: FakeAuctionRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        repository = FakeAuctionRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() = AuctionDetailViewModel(
        getAuctionDetailUseCase = GetAuctionDetailUseCase(repository),
        manageFavoriteAuctionUseCase = ManageFavoriteAuctionUseCase(repository),
        // Sin sesión: loadProfile() falla y el ViewModel sigue con currentUserId = null.
        profileManager = ProfileManager(
            repository = UnusedProfileRepository(),
            sessionManager = SessionManager(InMemoryTokenStorage())
        ),
        getAuctionBidHistoryUseCase = GetAuctionBidHistoryUseCase(repository),
        getBoostBalanceUseCase = GetBoostBalanceUseCase(repository),
        boostAuctionUseCase = BoostAuctionUseCase(repository)
    )

    // ---------- Regresión: recarga tras editar ----------

    @Test
    fun `una recarga forzada sustituye a la carga en curso y gana el dato nuevo`() {
        val viewModel = createViewModel()

        // Carga en curso (la que traerá los datos viejos).
        viewModel.loadAuction(AUCTION_ID)
        assertEquals(1, repository.requests.size)

        // Se guarda la edición y se fuerza la recarga.
        viewModel.loadAuction(AUCTION_ID, force = true)
        assertEquals(2, repository.requests.size)

        // El servidor responde primero a la nueva y la vieja llega tarde.
        repository.requests[1].complete(detail(minPrize = 1.0, description = "nueva"))
        repository.requests[0].complete(detail(minPrize = 12.0, description = "vieja"))

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(1.0, state.startingPrice, 0.0001)
        assertEquals("nueva", state.description)
    }

    @Test
    fun `una recarga normal se ignora mientras hay otra en curso`() {
        val viewModel = createViewModel()

        viewModel.loadAuction(AUCTION_ID)
        viewModel.loadAuction(AUCTION_ID)

        assertEquals(1, repository.requests.size)
    }

    @Test
    fun `una recarga normal se hace cuando no hay ninguna en curso`() {
        val viewModel = createViewModel()
        viewModel.loadAuction(AUCTION_ID)
        repository.requests[0].complete(detail())

        viewModel.loadAuction(AUCTION_ID)

        assertEquals(2, repository.requests.size)
    }

    @Test
    fun `una recarga forzada sin carga en curso tambien se hace`() {
        val viewModel = createViewModel()
        viewModel.loadAuction(AUCTION_ID)
        repository.requests[0].complete(detail(minPrize = 12.0))

        viewModel.loadAuction(AUCTION_ID, force = true)
        repository.requests[1].complete(detail(minPrize = 1.0))

        assertEquals(2, repository.requests.size)
        assertEquals(1.0, viewModel.uiState.value.startingPrice, 0.0001)
    }

    @Test
    fun `cancelar la carga anterior no deja un error en pantalla`() {
        val viewModel = createViewModel()
        viewModel.loadAuction(AUCTION_ID)

        viewModel.loadAuction(AUCTION_ID, force = true)

        val state = viewModel.uiState.value
        assertTrue(state.isLoading)
        assertNull(state.errorMessage)
    }

    @Test
    fun `varias recargas forzadas seguidas dejan el ultimo dato`() {
        val viewModel = createViewModel()

        viewModel.loadAuction(AUCTION_ID, force = true)
        viewModel.loadAuction(AUCTION_ID, force = true)
        viewModel.loadAuction(AUCTION_ID, force = true)
        assertEquals(3, repository.requests.size)

        repository.requests[2].complete(detail(description = "tercera"))
        repository.requests[0].complete(detail(description = "primera"))
        repository.requests[1].complete(detail(description = "segunda"))

        assertEquals("tercera", viewModel.uiState.value.description)
    }

    // ---------- Carga y errores ----------

    @Test
    fun `mientras carga se muestra isLoading y al terminar desaparece`() {
        val viewModel = createViewModel()

        viewModel.loadAuction(AUCTION_ID)
        assertTrue(viewModel.uiState.value.isLoading)

        repository.requests[0].complete(detail())
        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `si falla la carga se muestra el error`() {
        val viewModel = createViewModel()
        viewModel.loadAuction(AUCTION_ID)

        repository.requests[0].completeExceptionally(RuntimeException("sin red"))

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals("No se ha podido cargar el detalle de la subasta.", state.errorMessage)
    }

    @Test
    fun `tras un error se puede reintentar sin forzar`() {
        val viewModel = createViewModel()
        viewModel.loadAuction(AUCTION_ID)
        repository.requests[0].completeExceptionally(RuntimeException("sin red"))

        viewModel.loadAuction(AUCTION_ID)
        repository.requests[1].complete(detail(description = "ok"))

        assertEquals(2, repository.requests.size)
        val state = viewModel.uiState.value
        assertNull(state.errorMessage)
        assertEquals("ok", state.description)
    }

    @Test
    fun `un identificador vacio no hace ninguna peticion`() {
        val viewModel = createViewModel()

        viewModel.loadAuction("")

        assertEquals(0, repository.requests.size)
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals("El identificador de la subasta no es válido.", state.errorMessage)
    }

    // ---------- Mapeo a UI ----------

    @Test
    fun `una subasta proxima muestra el precio inicial como puja actual`() {
        val viewModel = createViewModel()
        viewModel.loadAuction(AUCTION_ID)

        repository.requests[0].complete(detail(minPrize = 5.0, lastBid = null))

        val state = viewModel.uiState.value
        assertEquals(5.0, state.startingPrice, 0.0001)
        assertEquals(5.0, state.currentBid, 0.0001)
        assertEquals(AuctionStatus.UPCOMING, state.status)
    }

    @Test
    fun `una descripcion nula se muestra vacia`() {
        val viewModel = createViewModel()
        viewModel.loadAuction(AUCTION_ID)

        repository.requests[0].complete(detail(description = null))

        assertEquals("", viewModel.uiState.value.description)
    }

    @Test
    fun `una descripcion vacia se muestra vacia`() {
        val viewModel = createViewModel()
        viewModel.loadAuction(AUCTION_ID)

        repository.requests[0].complete(detail(description = ""))

        assertEquals("", viewModel.uiState.value.description)
    }

    @Test
    fun `la duracion se muestra segun los dias de la subasta`() {
        val expected = mapOf(
            1 to "1 día",
            2 to "2 días",
            3 to "3 días",
            7 to "7 días",
            8 to "Duración no válida"
        )

        expected.forEach { (days, text) ->
            val viewModel = createViewModel()
            viewModel.loadAuction(AUCTION_ID)
            repository.requests.last().complete(detail(durationDays = days))

            assertEquals("Duración de $days días", text, viewModel.uiState.value.duration)
        }
    }

    @Test
    fun `sin creador en la respuesta el usuario se considera propietario`() {
        val viewModel = createViewModel()
        viewModel.loadAuction(AUCTION_ID)

        repository.requests[0].complete(detail(creatorId = null))

        assertTrue(viewModel.uiState.value.isOwner)
    }

    @Test
    fun `con otro creador y sin perfil el usuario no es propietario`() {
        val viewModel = createViewModel()
        viewModel.loadAuction(AUCTION_ID)

        repository.requests[0].complete(detail(creatorId = "otro-usuario"))

        assertFalse(viewModel.uiState.value.isOwner)
        assertNull(viewModel.uiState.value.currentUserId)
    }

    @Test
    fun `una subasta proxima no pide el historial de pujas`() {
        val viewModel = createViewModel()
        viewModel.loadAuction(AUCTION_ID)

        repository.requests[0].complete(detail(status = AuctionStatus.UPCOMING))

        assertEquals(0, repository.bidHistoryCalls)
        assertFalse(viewModel.uiState.value.bidHistoryError)
    }

    // ---------- Fixtures ----------

    private fun detail(
        status: AuctionStatus = AuctionStatus.UPCOMING,
        minPrize: Double = 10.0,
        lastBid: Double? = null,
        description: String? = "Descripcion",
        durationDays: Int = 3,
        creatorId: String? = "user-1"
    ): AuctionDetail {
        val startedAt = System.currentTimeMillis() + 2 * DAY_MILLIS
        return AuctionDetail(
            id = AUCTION_ID,
            status = status,
            cardName = "Piplup",
            cardImage = null,
            cardCategory = CardCategory.POKEMON,
            cardCollection = CardCollection.POKEMON_151,
            cardNumber = 393,
            cardState = CardCondition.GOOD,
            minPrize = minPrize,
            increment = 1.0,
            lastBid = lastBid,
            bidCount = 0,
            startedAt = startedAt,
            endsAt = startedAt + durationDays * DAY_MILLIS,
            description = description,
            creatorId = creatorId,
            creatorUsername = "PokeCollector",
            creatorAvatarNum = 1,
            isFavorite = false
        )
    }

    private companion object {
        const val AUCTION_ID = "auction-1"
        const val DAY_MILLIS = 86_400_000L
    }
}

/**
 * Repositorio falso: cada getAuctionById queda pendiente hasta que el test
 * completa su CompletableDeferred, para controlar el orden de las respuestas.
 */
private class FakeAuctionRepository : AuctionRepository {

    val requests = mutableListOf<CompletableDeferred<AuctionDetail>>()
    var bidHistoryCalls = 0

    override suspend fun getAuctionById(auctionId: String): AuctionDetail {
        val response = CompletableDeferred<AuctionDetail>()
        requests += response
        return response.await()
    }

    override suspend fun getBidHistory(auctionId: String): List<BidHistoryItem> {
        bidHistoryCalls++
        return emptyList()
    }

    // ManageFavoriteAuctionUseCase lee estos flujos al construirse.
    override val favorites: StateFlow<List<AuctionSummary>> =
        MutableStateFlow(emptyList())
    override val favoriteNotificationModes: StateFlow<Map<String, NotificationMode>> =
        MutableStateFlow(emptyMap())

    // ---- Sin uso en estos tests ----
    override suspend fun getAllAuctions(sort: AuctionSort): List<AuctionSummary> = unused()
    override suspend fun createAuction(request: CreateAuction): Auction = unused()
    override suspend fun updateAuction(request: UpdateAuction) = unused()
    override suspend fun getBoostBalance(): Double = unused()
    override suspend fun boostAuction(auctionId: String): Double = unused()
    override suspend fun placeBid(auctionId: String, amount: Double): Bid = unused()
    override suspend fun getMyAuctions(): List<AuctionActivity> = unused()
    override suspend fun getMyBids(): List<AuctionActivity> = unused()
    override suspend fun getFavorites(): List<AuctionSummary> = unused()
    override suspend fun removeFavorite(auctionId: String) = unused()
    override suspend fun addFavoriteNotificationMode(
        auction: AuctionSummary,
        mode: NotificationMode
    ) = unused()
    override suspend fun addFavoriteNotificationMode(
        auctionId: String,
        mode: NotificationMode
    ) = unused()
    override suspend fun changeFavoriteNotificationMode(
        auctionId: String,
        mode: NotificationMode
    ) = unused()

    private fun unused(): Nothing = error("No se usa en estos tests")
}

/** Sin sesión guardada: SessionManager no tendrá access token. */
private class InMemoryTokenStorage : TokenStorage {
    override fun saveTokens(tokens: SessionTokens) = Unit
    override fun getTokens(): SessionTokens? = null
    override fun clearTokens() = Unit
}

private class UnusedProfileRepository : ProfileRepository {
    override suspend fun getCurrentProfile(): Profile = unused()
    override suspend fun updateProfile(
        username: String?,
        description: String?,
        avatarNum: Int?
    ): Profile = unused()
    override suspend fun checkAccountDeletion(): AccountDeletionCheck = unused()
    override suspend fun requestAccountDeletion(): AccountDeletionStatus = unused()
    override suspend fun getPreferences(): Set<CardCategory> = unused()
    override suspend fun updatePreferences(preferences: Set<CardCategory>): Set<CardCategory> =
        unused()
    override suspend fun changePassword(currentPassword: String, newPassword: String) = unused()

    private fun unused(): Nothing = error("No se usa en estos tests")
}