package com.gps_g6.bestbiddertcg.feature.auction.data

import com.gps_g6.bestbiddertcg.core.network.NetworkModule.resolveImageUrl
import com.gps_g6.bestbiddertcg.feature.auction.data.remote.AuctionApi
import com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto.AuctionResponseDto
import com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto.CreateAuctionRequestDto
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.Auction
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionActivity
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionDetail
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionSort
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionStatus
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionSummary
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.CreateAuction
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.NotificationMode
import com.gps_g6.bestbiddertcg.feature.auction.domain.repository.AuctionRepository
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCategory
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCollection
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCondition
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto.PlaceBidRequestDto
import com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto.UpdateAuctionRequestDto
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.Bid
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.BidHistoryItem
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.UpdateAuction

// Implementa el repositorio y transforma los datos recibidos de la API.
class AuctionRepositoryImpl(
    private val api: AuctionApi
) : AuctionRepository {

    private val _favorites = MutableStateFlow<List<AuctionSummary>>(emptyList())
    override val favorites: StateFlow<List<AuctionSummary>> = _favorites.asStateFlow()

    private val _favoriteNotificationModes =
        MutableStateFlow<Map<String, NotificationMode>>(emptyMap())
    override val favoriteNotificationModes:
            StateFlow<Map<String, NotificationMode>> =
        _favoriteNotificationModes.asStateFlow()

    override suspend fun getAllAuctions(sort: AuctionSort): List<AuctionSummary> =
        api.getAllAuctions(if (sort == AuctionSort.POPULAR) "POPULARITY" else sort.name).map { dto ->
            AuctionSummary(
                id = dto.id,
                cardName = dto.cardName,
                cardImage = resolveImageUrl(dto.cardImage),
                currentBid = dto.currentBid,
                remainingDays = dto.remainingDays,
                cardState = CardCondition.fromApi(dto.cardState),
                cardCategory = dto.cardCategory
                    ?.takeIf { it.isNotBlank() }
                    ?.let(CardCategory::fromApi),
                cardCollection = dto.cardCollection
                    ?.takeIf { it.isNotBlank() }
                    ?.let(CardCollection::fromApi),
                cardNumber = dto.cardNumber,
                status = AuctionStatus.fromBackend(dto.status),
                boosted = dto.boosted,
                startsAt = dto.startedAt,
                endsAt = dto.endsAt
            )
        }

    override suspend fun getAuctionById(auctionId: String): AuctionDetail {
        val response = api.getAuctionById(auctionId)
        if (response.boosted) markFavoriteBoosted(auctionId)

        return AuctionDetail(
            id = response.id,
            status = AuctionStatus.fromBackend(response.status),
            cardName = response.cardName,
            cardImage = resolveImageUrl(response.cardImage),
            cardCategory = response.cardCategory
                ?.takeIf { it.isNotBlank() }
                ?.let(CardCategory::fromApi),
            cardCollection = response.cardCollection
                ?.takeIf { it.isNotBlank() }
                ?.let(CardCollection::fromApi),
            cardNumber = response.cardNumber,
            cardState = CardCondition.fromApi(response.cardState),
            minPrize = response.minPrize,
            increment = response.increment,
            lastBid = response.lastBid,
            bidCount = response.bidCount,
            startedAt = response.startedAt,
            endsAt = response.endsAt,
            description = response.description,
            creatorId = response.creator?.id,
            creatorUsername = response.creator?.username,
            creatorAvatarNum = response.creator?.avatarNum,
            isFavorite = response.isFavorite ?: false,
            boosted = response.boosted,
            notificationMode = response.notificationMode?.let {
                runCatching { NotificationMode.valueOf(it) }.getOrNull()
            }
        )
    }

    override suspend fun getBoostBalance(): Double = api.getBoostBalance().balance

    override suspend fun boostAuction(auctionId: String): Double {
        val result = api.boostAuction(auctionId)
        markFavoriteBoosted(auctionId)
        return result.balanceAfter
    }

    private fun markFavoriteBoosted(auctionId: String) {
        _favorites.update { list ->
            list.map { if (it.id == auctionId) it.copy(boosted = true) else it }
        }
    }

    // Realizar una puja y convertir la respuesta al modelo de dominio.
    override suspend fun placeBid(auctionId: String, amount: Double): Bid {
        val response = api.placeBid(
            auctionId = auctionId,
            request = PlaceBidRequestDto(amount = amount)
        )

        return Bid(
            id = response.id,
            auctionId = response.auctionId,
            bidderId = response.bidderId,
            bidderUsername = response.bidderUsername,
            amount = response.amount,
            timestamp = response.timestamp
        )
    }

    override suspend fun getBidHistory(auctionId: String): List<BidHistoryItem> =
        api.getBidHistory(auctionId).map { dto ->
            BidHistoryItem(
                bidderId = dto.bidderId,
                bidderName = dto.bidderName,
                bidderAvatar = dto.bidderAvatar,
                amount = dto.amount
            )
        }

    override suspend fun getMyAuctions(): List<AuctionActivity> =
        api.getMyAuctions().filterNot { it.status == "CANCELLED" }.map { dto ->
            val status = AuctionStatus.fromBackend(dto.status)
            AuctionActivity(
                id = dto.id, auctionId = dto.id, cardName = dto.cardName,
                imageUrl = resolveImageUrl(dto.cardImage),
                amount = if (status == AuctionStatus.UPCOMING) dto.minPrize else dto.currentBid,
                status = status, startsAt = dto.startedAt, endsAt = dto.endsAt,
                winner = dto.winnerUsername, boosted = dto.boosted
            )
        }

    override suspend fun getMyBids(): List<AuctionActivity> =
        api.getMyBids().filterNot { it.status == "CANCELLED" }.mapIndexed { index, dto ->
            AuctionActivity(
                id = "${dto.auctionId}-$index", auctionId = dto.auctionId,
                cardName = dto.cardName, imageUrl = resolveImageUrl(dto.cardImage),
                amount = dto.amount, status = AuctionStatus.fromBackend(dto.status),
                isBid = true, winning = dto.iAmWinning, boosted = dto.boosted
            )
        }

    override suspend fun createAuction(request: CreateAuction): Auction {
        val response = api.createAuction(
            CreateAuctionRequestDto(
                creator_id = request.creatorId,
                creator_username = request.creatorUsername,
                card_id = request.cardId,
                description = request.description,
                min_prize = request.minPrize,
                started_at = request.startedAt,
                duration_in_days = request.durationInDays
            )
        )
        return response.toDomain()
    }

    override suspend fun updateAuction(request: UpdateAuction) {
        api.updateAuction(
            auctionId = request.auctionId,
            request = UpdateAuctionRequestDto(
                description = request.description,
                min_prize = request.minPrize,
                started_at = request.startedAt,
                duration_in_days = request.durationInDays
            )
        )
    }

    override suspend fun getFavorites(): List<AuctionSummary> {
        val favoritesWithModes = api.getFavorites().map { dto ->

            val auction = AuctionSummary(
                id = dto.id,
                cardName = dto.cardName,
                cardImage = resolveImageUrl(dto.cardImage),
                currentBid = dto.currentBid,
                remainingDays = dto.remainingDays,
                cardState = CardCondition.fromApi(dto.cardState),
                cardCategory = dto.cardCategory
                    ?.takeIf { it.isNotBlank() }
                    ?.let(CardCategory::fromApi),
                cardCollection = dto.cardCollection
                    ?.takeIf { it.isNotBlank() }
                    ?.let(CardCollection::fromApi),
                cardNumber = dto.cardNumber,
                status = AuctionStatus.fromBackend(dto.status),
                boosted = dto.boosted
            )

            val mode = NotificationMode.valueOf(
                requireNotNull(dto.notificationMode) {
                    "Missing notificationMode for favorite ${dto.id}"
                }
            )

            auction to mode
        }

        // Backend devuelve primero los favoritos más recientes.
        val ordered = favoritesWithModes.reversed()

        _favoriteNotificationModes.value = ordered.associate { (auction, mode) ->
            auction.id to mode
        }

        val auctions = ordered.map { (auction, _) -> auction }

        _favorites.value = auctions

        return auctions
    }

    override suspend fun removeFavorite(auctionId: String) {
        api.removeFavorite(auctionId)
        // Solo llega aquí si el backend respondió OK.

        _favorites.update { list ->
            list.filterNot { it.id == auctionId }
        }

        _favoriteNotificationModes.update { modes ->
            modes - auctionId
        }
    }

    override suspend fun addFavoriteNotificationMode(
        auction: AuctionSummary,
        mode: NotificationMode
    ) {
        api.addFavorite(
            auctionId = auction.id,
            notificationMode = mode.name // Envía "NONE", "BASIC" o "ALL"
        )
        // Solo llega aquí si el backend respondió OK. Evita duplicados.
        _favorites.update { list ->
            if (list.any { it.id == auction.id }) list else list + auction
        }

        _favoriteNotificationModes.update { modes ->
            modes + (auction.id to mode)
        }
    }

    override suspend fun addFavoriteNotificationMode(
        auctionId: String,
        mode: NotificationMode
    ) {
        api.addFavorite(
            auctionId = auctionId,
            notificationMode = mode.name
        )
        // Solo llega aquí si el backend respondió OK: recargamos para meter el nuevo elemento.
        try {
            getFavorites()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // El favorito ya está guardado en el backend; si falla la recarga no es un error del añadir.
        }
    }

    override suspend fun changeFavoriteNotificationMode(
        auctionId: String,
        mode: NotificationMode
    ) {
        api.changeFavoriteNotificationMode(
            auctionId = auctionId,
            notificationMode = mode.name // Envía "NONE", "BASIC" o "ALL"
        )

        _favoriteNotificationModes.update { modes ->
            modes + (auctionId to mode)
        }
    }
}


private fun AuctionResponseDto.toDomain(): Auction = Auction(
    id = id,
    creatorId = creator_id,
    creatorUsername = creator_username,
    card = card.name,
    collection = card.collection.orEmpty(),
    minPrize = min_prize,
    startedAt = startedAt,
    durationInDays = durationInDays,
    endsAt = endsAt,
    status = AuctionStatus.fromBackend(status),
    image = resolveImageUrl(card.image).orEmpty(),
    category = card.category,
    condition = CardCondition.fromApi(card.state)
)