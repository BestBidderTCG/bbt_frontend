package com.gps_g6.bestbiddertcg.feature.wallet.presentation

import org.junit.Assert.assertEquals
import org.junit.Test

class ExpiryInputSanitizerTest {

    @Test
    fun `keeps a valid expiry`() {
        assertEquals("1228", sanitizeExpiryInput("1228"))
    }

    @Test
    fun `accepts months 10 to 12`() {
        assertEquals("10", sanitizeExpiryInput("10"))
        assertEquals("11", sanitizeExpiryInput("11"))
        assertEquals("12", sanitizeExpiryInput("12"))
    }

    @Test
    fun `prefixes a zero when the first digit is 2 to 9`() {
        assertEquals("05", sanitizeExpiryInput("5"))
        assertEquals("02", sanitizeExpiryInput("2"))
        assertEquals("09", sanitizeExpiryInput("9"))
    }

    @Test
    fun `rejects month zero`() {
        assertEquals("0", sanitizeExpiryInput("00"))
    }

    @Test
    fun `rejects months greater than 12`() {
        assertEquals("1", sanitizeExpiryInput("13"))
        assertEquals("1", sanitizeExpiryInput("19"))
    }

    @Test
    fun `ignores non digits and keeps at most four digits`() {
        assertEquals("1228", sanitizeExpiryInput("12/28 99"))
    }

    @Test
    fun `returns empty for empty input`() {
        assertEquals("", sanitizeExpiryInput(""))
    }
}