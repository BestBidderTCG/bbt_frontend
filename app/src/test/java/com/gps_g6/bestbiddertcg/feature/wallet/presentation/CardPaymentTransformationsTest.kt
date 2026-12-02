package com.gps_g6.bestbiddertcg.feature.wallet.presentation

import androidx.compose.ui.text.AnnotatedString
import org.junit.Assert.assertEquals
import org.junit.Test

class CardPaymentTransformationsTest {

    private val cardTransformation = CardNumberTransformation()
    private val expiryTransformation = ExpiryTransformation()

    // CARD NUMBER FORMATTING

    @Test
    fun `formats card number in groups of four`() {
        val result = cardTransformation.filter(
            AnnotatedString("1234567890123456")
        )

        assertEquals(
            "1234 5678 9012 3456",
            result.text.text
        )
    }

    @Test
    fun `formats incomplete card number`() {
        val result = cardTransformation.filter(
            AnnotatedString("123456")
        )

        assertEquals(
            "1234 56",
            result.text.text
        )
    }

    @Test
    fun `keeps short card number unchanged`() {
        val result = cardTransformation.filter(
            AnnotatedString("123")
        )

        assertEquals("123", result.text.text)
    }

    @Test
    fun `keeps empty card number unchanged`() {
        val result = cardTransformation.filter(
            AnnotatedString("")
        )

        assertEquals("", result.text.text)
    }

    @Test
    fun `maps card number cursor position correctly`() {
        val result = cardTransformation.filter(
            AnnotatedString("12345678")
        )

        assertEquals(
            5,
            result.offsetMapping.transformedToOriginal(6)
        )

        assertEquals(
            6,
            result.offsetMapping.originalToTransformed(5)
        )
    }

    // EXPIRATION DATE FORMATTING

    @Test
    fun `formats expiration date with slash`() {
        val result = expiryTransformation.filter(
            AnnotatedString("1228")
        )

        assertEquals("12/28", result.text.text)
    }

    @Test
    fun `keeps incomplete expiration date unchanged`() {
        val result = expiryTransformation.filter(
            AnnotatedString("12")
        )

        assertEquals("12", result.text.text)
    }

    @Test
    fun `formats expiration date with three digits`() {
        val result = expiryTransformation.filter(
            AnnotatedString("123")
        )

        assertEquals("12/3", result.text.text)
    }

    @Test
    fun `keeps empty expiration date unchanged`() {
        val result = expiryTransformation.filter(
            AnnotatedString("")
        )

        assertEquals("", result.text.text)
    }

    @Test
    fun `maps expiration date cursor position correctly`() {
        val result = expiryTransformation.filter(
            AnnotatedString("1228")
        )

        assertEquals(
            2,
            result.offsetMapping.transformedToOriginal(3)
        )

        assertEquals(
            4,
            result.offsetMapping.originalToTransformed(3)
        )
    }
}
