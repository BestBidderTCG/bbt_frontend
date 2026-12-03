package com.gps_g6.bestbiddertcg.feature.wallet.presentation

internal data class MovementTexts(
    val title: String,
    val subtitle: String
)

private val LAST_DIGITS = Regex("(\\d{4})\\s*$")

/**
 * Título y subtítulo de un movimiento a partir de su tipo y de la descripción que manda el backend.
 * Si la descripción no tiene el formato esperado, se deja tal cual para no perder información.
 */
internal fun movementTexts(type: String, description: String): MovementTexts = when (type) {
    "TOP_UP" -> MovementTexts(
        title = "Recarga de saldo",
        subtitle = LAST_DIGITS.find(description)
            ?.let { "Tarjeta ···· ${it.groupValues[1]}" }
            ?: description
    )

    "BID_HOLD" -> MovementTexts(
        title = "Saldo retenido",
        subtitle = description.removePrefix("Retención por ").capitalized()
    )

    "BID_REFUND" -> MovementTexts(
        title = "Saldo liberado",
        subtitle = description.removePrefix("Devolución por ").capitalized()
    )

    "AUCTION_PURCHASE" -> MovementTexts(
        title = "Subasta ganada",
        subtitle = description.removePrefix("Compra de ").removeSuffix(" en subasta")
    )

    "AUCTION_SALE" -> MovementTexts(
        title = "Subasta vendida",
        subtitle = description.removePrefix("Venta de ").removeSuffix(" en subasta")
    )

    "AUCTION_BOOST" -> MovementTexts(
        title = "Subasta potenciada",
        subtitle = description.removePrefix("Potenciar subasta de ")
    )

    else -> MovementTexts(title = description, subtitle = "")
}

private fun String.capitalized(): String = replaceFirstChar { it.uppercase() }