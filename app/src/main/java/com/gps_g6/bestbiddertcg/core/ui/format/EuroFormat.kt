package com.gps_g6.bestbiddertcg.core.ui.format

import java.util.Locale

/** Para que los dineros y el dinero este en español (plan de producto) */
fun formatEuro(amount: Double): String = String.format(Locale.forLanguageTag("es-ES"), "%,.2f €", amount)