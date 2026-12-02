package com.gps_g6.bestbiddertcg.feature.auction.presentation

import com.gps_g6.bestbiddertcg.core.ui.format.formatEuro
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionActivity
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionStatus
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

fun AuctionActivity.toActivityUi(): AuctionUiModel {
    val bidOutcome = if (isBid) {
        when (status) {
            AuctionStatus.ACTIVE -> when (winning) {
                true -> BidOutcome.LEADING
                false -> BidOutcome.OUTBID
                null -> BidOutcome.UNKNOWN
            }
            AuctionStatus.FINISHED -> when (winning) {
                true -> BidOutcome.WON
                false -> BidOutcome.LOST
                null -> BidOutcome.UNKNOWN
            }
            AuctionStatus.UPCOMING -> BidOutcome.UNKNOWN
        }
    } else null
    val detail = if (bidOutcome != null) {
        when (bidOutcome) {
            BidOutcome.LEADING -> "Va ganando"
            BidOutcome.OUTBID -> "Puja superada"
            BidOutcome.WON -> "Ha ganado"
            BidOutcome.LOST -> "No ganada"
            BidOutcome.UNKNOWN -> "Puja realizada"
        }
    } else when (status) {
        AuctionStatus.UPCOMING -> startsAt?.let {
            "Inicio: " + DateTimeFormatter.ofPattern("dd/MM HH:mm")
                .withZone(ZoneId.systemDefault()).format(Instant.ofEpochMilli(it))
        } ?: "Próximamente"
        AuctionStatus.ACTIVE -> remainingDays?.let { if (it == 1) "1 día" else if (it == 0) "Menos de 1 día" else "$it días" }
            ?: endsAt?.let {
                val hours = ((it - System.currentTimeMillis()).coerceAtLeast(0L) / 3_600_000)
                if (hours >= 24) "${hours / 24}d ${hours % 24}h" else if (hours == 0L) "Menos de 1 h" else "${hours}h"
            } ?: "En curso"
        AuctionStatus.FINISHED -> winner?.let { "Ganador: $it" } ?: "Sin ganador"
    }
    return AuctionUiModel(id, cardName, formatEuro(amount), status, detail,
        imageUrl = imageUrl, auctionId = auctionId, priceLabel = when {
            isBid -> "Importe de la puja"
            status == AuctionStatus.FINISHED && winner == null -> "Precio inicial"
            else -> null
        }, bidOutcome = bidOutcome, boosted = boosted)
}