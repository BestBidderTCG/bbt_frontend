package com.gps_g6.bestbiddertcg.core.ui.format

import org.junit.Assert.assertEquals
import org.junit.Test

class EuroFormatTest {
    @Test
    fun `amounts use Spanish decimal and grouping separators`() {
        assertEquals("200,50 €", formatEuro(200.5))
        assertEquals("1.190,00 €", formatEuro(1190.0))
        assertEquals("0,75 €", formatEuro(0.75))
        assertEquals("0,00 €", formatEuro(0.0))
    }
}
