package com.gps_g6.bestbiddertcg.feature.card.data

import com.gps_g6.bestbiddertcg.core.network.NetworkModule
import com.gps_g6.bestbiddertcg.feature.card.data.remote.CardApi
import com.gps_g6.bestbiddertcg.feature.card.domain.repository.CardRepository
import com.gps_g6.bestbiddertcg.feature.card.domain.usecase.CreateCardUseCase
import com.gps_g6.bestbiddertcg.feature.card.domain.usecase.DeleteCardUseCase
import com.gps_g6.bestbiddertcg.feature.card.domain.usecase.GetCardDetailsUseCase
import com.gps_g6.bestbiddertcg.feature.card.domain.usecase.GetMyCardsUseCase
import com.gps_g6.bestbiddertcg.feature.card.domain.usecase.UpdateCardUseCase

object CardModule {

    private val cardApi: CardApi by lazy {
        NetworkModule.retrofit.create(CardApi::class.java)
    }

    val cardRepository: CardRepository by lazy {
        CardRepositoryImpl(cardApi)
    }

    val getMyCardsUseCase: GetMyCardsUseCase by lazy {
        GetMyCardsUseCase(cardRepository)
    }

    val getCardDetailsUseCase: GetCardDetailsUseCase by lazy {
        GetCardDetailsUseCase(cardRepository)
    }

    val createCardUseCase: CreateCardUseCase by lazy {
        CreateCardUseCase(cardRepository)
    }

    val updateCardUseCase: UpdateCardUseCase by lazy {
        UpdateCardUseCase(cardRepository)
    }

    val deleteCardUseCase: DeleteCardUseCase by lazy {
        DeleteCardUseCase(cardRepository)
    }
}