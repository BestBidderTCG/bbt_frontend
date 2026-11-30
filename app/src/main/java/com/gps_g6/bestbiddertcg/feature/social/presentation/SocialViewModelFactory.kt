package com.gps_g6.bestbiddertcg.feature.social.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.gps_g6.bestbiddertcg.feature.social.domain.repository.SocialRepository

class SocialViewModelFactory(private val repository: SocialRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(SocialViewModel::class.java))
        return SocialViewModel(repository) as T
    }
}
