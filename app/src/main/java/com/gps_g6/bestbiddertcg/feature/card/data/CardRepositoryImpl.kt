package com.gps_g6.bestbiddertcg.feature.card.data

import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionStatus
import com.gps_g6.bestbiddertcg.feature.card.data.remote.CardApi
import com.gps_g6.bestbiddertcg.feature.card.data.remote.dto.CardDto
import com.gps_g6.bestbiddertcg.feature.card.data.remote.dto.CardSummaryDto
import com.gps_g6.bestbiddertcg.feature.card.data.remote.dto.CreateCardRequestDto
import com.gps_g6.bestbiddertcg.feature.card.data.remote.dto.UpdateCardRequestDto
import com.gps_g6.bestbiddertcg.feature.card.domain.model.Card
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardAuction
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCategory
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCollection
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCondition
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardImageUpload
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardSummary
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CreateCard
import com.gps_g6.bestbiddertcg.feature.card.domain.model.UpdateCard
import com.gps_g6.bestbiddertcg.feature.card.domain.repository.CardRepository
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class CardRepositoryImpl(
    private val api: CardApi
) : CardRepository {

    private val updateCardJson = Json {
        explicitNulls = true
        encodeDefaults = true
    }

    override suspend fun getMyCards(): List<CardSummary> {
        return api.getMyCards().map { it.toSummary() }
    }

    override suspend fun getCardDetails(cardId: String): Card {
        return api.getCardDetails(cardId).toDomain()
    }

    override suspend fun createCard(
        card: CreateCard,
        image: CardImageUpload
    ): Card {
        val request = CreateCardRequestDto(
            name = card.name,
            category = card.category.apiValue,
            collection = card.collection?.apiValue,
            num = card.num,
            state = card.state.apiValue,
            description = card.description
        )

        val json = Json.encodeToString<CreateCardRequestDto>(request)

        val dataBody = json.toRequestBody(
            "application/json".toMediaType()
        )

        val imageBody = image.bytes.toRequestBody(
            image.mimeType.toMediaType()
        )

        val imagePart = MultipartBody.Part.createFormData(
            "image",
            image.fileName,
            imageBody
        )

        return api.createCard(
            data = dataBody,
            image = imagePart
        ).toDomain()
    }

    override suspend fun updateCard(
        cardId: String,
        card: UpdateCard,
        image: CardImageUpload?
    ): Card {
        val request = UpdateCardRequestDto(
            name = card.name,
            category = card.category.apiValue,
            collection = card.collection?.apiValue,
            num = card.num,
            state = card.state.apiValue,
            description = card.description
        )

        val json = updateCardJson.encodeToString<UpdateCardRequestDto>(request)

        val dataBody = json.toRequestBody(
            "application/json".toMediaType()
        )

        val imagePart = image?.let {
            MultipartBody.Part.createFormData(
                "image",
                it.fileName,
                it.bytes.toRequestBody(it.mimeType.toMediaType())
            )
        }

        return api.updateCard(
            cardId = cardId,
            data = dataBody,
            image = imagePart
        ).toDomain()
    }

    override suspend fun deleteCard(cardId: String) {
        api.deleteCard(cardId)
    }

    private fun CardSummaryDto.toSummary(): CardSummary =
        CardSummary(
            id = id,
            name = name,
            image = image,
            category = category
                .takeIf { it.isNotBlank() }
                ?.let(CardCategory::fromApi),
            inAuction = inAuction
        )

    private fun CardDto.toDomain(): Card =
        Card(
            id = id,
            ownerId = ownerId,
            name = name,
            image = image,
            category = category
                ?.takeIf { it.isNotBlank() }
                ?.let(CardCategory::fromApi),
            collection = collection
                ?.takeIf { it.isNotBlank() }
                ?.let(CardCollection::fromApi),
            num = num,
            state = CardCondition.fromApi(state),
            description = description,
            createdAt = createdAt,
            auction = auction?.let {
                CardAuction(
                    id = it.id,
                    status = AuctionStatus.fromBackend(it.status)
                )
            }
        )
}
