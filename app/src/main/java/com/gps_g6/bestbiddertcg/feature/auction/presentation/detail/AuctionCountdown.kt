package com.gps_g6.bestbiddertcg.feature.auction.presentation.detail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay

internal fun formatCountdown(milliseconds: Long): String {
    if (milliseconds <= 0) return "00:00:00"

    val totalSeconds = milliseconds / 1000
    val days = totalSeconds / 86400
    val hours = (totalSeconds % 86400) / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60

    return if (days > 0) {
        "${days}d ${hours}h ${minutes}m"
    } else {
        "%02d:%02d:%02d".format(hours, minutes, seconds)
    }
}

@Composable
internal fun rememberCountdownText(
    targetMillis: Long,
    fallback: String,
    onFinished: () -> Unit
): String {
    var text by remember(targetMillis) {
        mutableStateOf(
            if (targetMillis > 0) formatCountdown(targetMillis - System.currentTimeMillis()) else fallback
        )
    }
    val latestOnFinished by rememberUpdatedState(onFinished)

    LaunchedEffect(targetMillis) {
        if (targetMillis <= 0) return@LaunchedEffect
        while (true) {
            val remaining = targetMillis - System.currentTimeMillis()
            text = formatCountdown(remaining)
            if (remaining <= 0) {
                latestOnFinished()
                break
            }
            delay(minOf(remaining, 1_000L))
        }
    }

    return if (targetMillis > 0) text else fallback
}