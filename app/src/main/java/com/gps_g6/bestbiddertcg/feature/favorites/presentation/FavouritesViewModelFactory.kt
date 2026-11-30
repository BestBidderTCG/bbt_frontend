package com.gps_g6.bestbiddertcg.feature.favorites.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.GetFavouritesUseCase
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.ManageFavoriteAuctionUseCase

// Crea el ViewModel con las dependencias necesarias.
class FavouritesViewModelFactory(
    private val getFavouritesUseCase: GetFavouritesUseCase,
    private val manageFavouriteAuctionsUseCase: ManageFavoriteAuctionUseCase
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        // Comprueba que se solicita la clase ExploreViewModel.
        if (modelClass.isAssignableFrom(FavouritesViewModel::class.java)) {

            // Suprime la advertencia de unchecked cast (por el tipo generico).
            @Suppress("UNCHECKED_CAST")

            // Crea y devuelve el ViewModel.
            return FavouritesViewModel(
                getFavouritesUseCase = getFavouritesUseCase,
                manageFavouriteAuctionsUseCase
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
