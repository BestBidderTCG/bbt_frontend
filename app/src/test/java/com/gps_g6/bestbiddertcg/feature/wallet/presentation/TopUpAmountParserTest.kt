package com.gps_g6.bestbiddertcg.feature.wallet.presentation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TopUpAmountParserTest {

    @Test
    fun `parses amount with dot`() {
        assertEquals(12.50, TopUpAmountParser.parse("12.50")!!, 0.0)
    }

    @Test
    fun `parses amount with comma`() {
        assertEquals(12.50, TopUpAmountParser.parse("12,50")!!, 0.0)
    }

    @Test
    fun `returns null for non numeric text`() {
        assertNull(TopUpAmountParser.parse("invalid"))
    }

    @Test
    fun `returns null for empty text`() {
        assertNull(TopUpAmountParser.parse(""))
    }

    @Test
    fun `returns null for zero`() {
        assertNull(TopUpAmountParser.parse("0"))
    }

    @Test
    fun `returns null for negative amount`() {
        assertNull(TopUpAmountParser.parse("-10"))
    }
}