package com.gps_g6.bestbiddertcg.feature.wallet.presentation

import com.gps_g6.bestbiddertcg.feature.wallet.domain.model.PaymentCardInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PaymentCardInputFactoryTest {

    private val cardNumber = "4111111111111111"
    private val cardholder = "Test User"
    private val expiration = "12/28"
    private val cvv = "123"

    @Test
    fun `creates input from valid data`() {
        val result = PaymentCardInputFactory.create(
            cardNumber,
            cardholder,
            expiration,
            cvv
        )

        assertEquals(
            PaymentCardInput(
                cardNumber = cardNumber,
                holderName = cardholder,
                expiryMonth = 12,
                expiryYear = 2028,
                cvv = cvv
            ),
            result
        )
    }

    @Test
    fun `trims cardholder name`() {
        val result = PaymentCardInputFactory.create(
            cardNumber,
            "  Test User  ",
            expiration,
            cvv
        )

        assertEquals("Test User", result?.holderName)
    }

    @Test
    fun `returns null when expiration has no slash`() {
        val result = PaymentCardInputFactory.create(
            cardNumber,
            cardholder,
            "1228",
            cvv
        )

        assertNull(result)
    }

    @Test
    fun `returns null when expiration month is zero`() {
        val result = PaymentCardInputFactory.create(
            cardNumber,
            cardholder,
            "00/28",
            cvv
        )

        assertNull(result)
    }

    @Test
    fun `returns null when expiration month is greater than 12`() {
        val result = PaymentCardInputFactory.create(
            cardNumber,
            cardholder,
            "13/28",
            cvv
        )

        assertNull(result)
    }

    @Test
    fun `converts two digit year to 20xx`() {
        val result = PaymentCardInputFactory.create(
            cardNumber,
            cardholder,
            "12/35",
            cvv
        )

        assertEquals(2035, result?.expiryYear)
    }

    @Test
    fun `keeps four digit year unchanged`() {
        val result = PaymentCardInputFactory.create(
            cardNumber,
            cardholder,
            "12/2035",
            cvv
        )

        assertEquals(2035, result?.expiryYear)
    }

    @Test
    fun `returns null when card number has less than 16 digits`() {
        val result = PaymentCardInputFactory.create(
            "411111111111111",
            cardholder,
            expiration,
            cvv
        )

        assertNull(result)
    }

    @Test
    fun `returns null when card number has more than 16 digits`() {
        val result = PaymentCardInputFactory.create(
            "41111111111111111",
            cardholder,
            expiration,
            cvv
        )

        assertNull(result)
    }

    @Test
    fun `returns null when cvv has less than 3 digits`() {
        val result = PaymentCardInputFactory.create(
            cardNumber,
            cardholder,
            expiration,
            "12"
        )

        assertNull(result)
    }

    @Test
    fun `returns null when cvv has more than 3 digits`() {
        val result = PaymentCardInputFactory.create(
            cardNumber,
            cardholder,
            expiration,
            "1234"
        )

        assertNull(result)
    }

    @Test
    fun `returns null when cardholder is blank`() {
        val result = PaymentCardInputFactory.create(
            cardNumber,
            "   ",
            expiration,
            cvv
        )

        assertNull(result)
    }

    @Test
    fun `returns null when expiration year is incomplete`() {
        val input = PaymentCardInputFactory.create(
            cardNumber = "4111111111111111",
            cardholder = "Test User",
            expiration = "12/2",
            cvv = "123"
        )

        assertNull(input)
    }
}
