package com.gps_g6.bestbiddertcg.feature.favorites.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.GetFavoritesUseCase
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.ManageFavoriteAuctionUseCase

// Crea el ViewModel con las dependencias necesarias.
class FavoritesViewModelFactory(
    private val getFavoritesUseCase: GetFavoritesUseCase,
    private val manageFavoriteAuctionsUseCase: ManageFavoriteAuctionUseCase
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        // Comprueba que se solicita la clase ExploreViewModel.
        if (modelClass.isAssignableFrom(FavoritesViewModel::class.java)) {

            // Suprime la advertencia de unchecked cast (por el tipo generico).
            @Suppress("UNCHECKED_CAST")

            // Crea y devuelve el ViewModel.
            return FavoritesViewModel(
                getFavoritesUseCase = getFavoritesUseCase,
                manageFavoriteAuctionsUseCase
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
