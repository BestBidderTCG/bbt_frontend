
package com.gps_g6.bestbiddertcg.feature.auction.data

import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.GetBoostBalanceUseCase
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.BoostAuctionUseCase
import com.gps_g6.bestbiddertcg.core.network.NetworkModule
import com.gps_g6.bestbiddertcg.feature.auction.data.remote.AuctionApi
import com.gps_g6.bestbiddertcg.feature.auction.domain.repository.AuctionRepository
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.CreateAuctionUseCase
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.UpdateAuctionUseCase
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.GetAuctionDetailUseCase
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.ManageFavoriteAuctionUseCase
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.PlaceBidUseCase
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.GetAuctionBidHistoryUseCase
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.GetMyAuctionsUseCase
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.GetMyBidsUseCase

// Proporciona las dependencias necesarias para la funcionalidad de subastas.
object AuctionModule {

    // Crea la API de subastas utilizando la instancia compartida de Retrofit.
    private val auctionApi: AuctionApi by lazy {
        NetworkModule.retrofit.create(AuctionApi::class.java)
    }

    // Crea el repositorio que utilizará la capa de dominio.
    val auctionRepository: AuctionRepository by lazy {
        AuctionRepositoryImpl(auctionApi)
    }

    // Crea el caso de uso para crear una nueva subasta.
    val createAuctionUseCase: CreateAuctionUseCase by lazy {
        CreateAuctionUseCase(auctionRepository)
    }

    // Crea el caso de uso para editar una subasta.
    val updateAuctionUseCase: UpdateAuctionUseCase by lazy {
        UpdateAuctionUseCase(auctionRepository)
    }


    // Crea el caso de uso para consultar el detalle de una subasta.
    val getAuctionDetailUseCase: GetAuctionDetailUseCase by lazy {
        GetAuctionDetailUseCase(auctionRepository)
    }

    val manageFavoriteAuctionUseCase : ManageFavoriteAuctionUseCase by lazy {
        ManageFavoriteAuctionUseCase(auctionRepository)
    }


    // Crea el caso de uso para consultar el historial de pujas de una subasta.
    val getAuctionBidHistoryUseCase: GetAuctionBidHistoryUseCase by lazy {
        GetAuctionBidHistoryUseCase(auctionRepository)
    }

    val getMyAuctionsUseCase by lazy { GetMyAuctionsUseCase(auctionRepository) }
    val getMyBidsUseCase by lazy { GetMyBidsUseCase(auctionRepository) }

    val getBoostBalanceUseCase by lazy { GetBoostBalanceUseCase(auctionRepository) }
    val boostAuctionUseCase by lazy { BoostAuctionUseCase(auctionRepository) }

    // Crea el caso de uso para realizar pujas.
    val placeBidUseCase: PlaceBidUseCase by lazy {
        PlaceBidUseCase(auctionRepository)
    }
}
