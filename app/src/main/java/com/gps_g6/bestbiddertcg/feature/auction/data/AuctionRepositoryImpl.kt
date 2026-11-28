package com.gps_g6.bestbiddertcg.feature.auction.data

import com.gps_g6.bestbiddertcg.core.network.NetworkModule.resolveImageUrl
import com.gps_g6.bestbiddertcg.feature.auction.data.remote.AuctionApi
import com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto.AuctionResponseDto
import com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto.CreateAuctionRequestDto
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.Auction
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionDetail
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionSort
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionStatus
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionSummary
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.CreateAuction
import com.gps_g6.bestbiddertcg.feature.auction.domain.repository.AuctionRepository
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCategory
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCollection
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCondition
import com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto.PlaceBidRequestDto
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.Bid
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.BidHistoryItem

// Implementa el repositorio y transforma los datos recibidos de la API.
class AuctionRepositoryImpl(
    private val api: AuctionApi
) : AuctionRepository {

    override suspend fun getAllAuctions(sort: AuctionSort): List<AuctionSummary> =
        api.getAllAuctions(sort.name).map { dto ->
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
                status = AuctionStatus.fromBackend(dto.status)
            )
        }

    override suspend fun getAuctionById(auctionId: String): AuctionDetail {
        val response = api.getAuctionById(auctionId)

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
            isFavorite = response.isFavorite ?: false
        )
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