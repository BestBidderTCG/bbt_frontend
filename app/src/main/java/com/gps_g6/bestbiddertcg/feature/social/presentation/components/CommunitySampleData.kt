package com.gps_g6.bestbiddertcg.feature.social.presentation

import com.gps_g6.bestbiddertcg.feature.profile.presentation.ProfileSampleData
import com.gps_g6.bestbiddertcg.feature.profile.presentation.ProfileUiState

enum class CommunityTab { FOLLOWING, FOLLOWERS }

data class CollectorUiModel(
    val id: String,
    val username: String,
    val avatarNum: Int? = null
)

/** Datos de prueba: se eliminarán cuando se conecte la API. */
object CommunitySampleData {
    val collectors = (1..30).map { index ->
        CollectorUiModel("collector-$index", when (index) {
            1 -> "ColeccionistaTCG"
            2 -> "PokeTrainer"
            3 -> "CardCollector"
            4 -> "TCGFan"
            else -> "Coleccionista$index"
        }, index)
    }
    val followingIds = collectors.take(24).map { it.id }.toSet()
    val followerIds = collectors.drop(12).map { it.id }.toSet()

    /** Perfil público ficticio: en la integración se consultará por ID. */
    fun profileFor(collector: CollectorUiModel): ProfileUiState =
        ProfileSampleData.profile.copy(
            username = collector.username,
            avatarNum = collector.avatarNum,
            email = "",
            description = when (collector.id) {
                "collector-1" -> "Coleccionista de cartas Pokémon. Me encantan las cartas de tipo agua y completar nuevas colecciones."
                "collector-2" -> "Aficionado al TCG y a descubrir nuevas cartas para mi colección."
                "collector-3" -> "Colecciono cartas de diferentes expansiones de Pokémon."
                "collector-4" -> null
                else -> "Coleccionista de cartas Pokémon TCG."
            }
        )
}
