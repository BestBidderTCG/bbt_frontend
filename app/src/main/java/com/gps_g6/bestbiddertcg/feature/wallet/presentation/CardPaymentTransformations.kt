package com.gps_g6.bestbiddertcg.feature.wallet.presentation

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

class CardNumberTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val formatted = raw.chunked(4).joinToString(" ")

        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                return if (offset <= 0) 0 else offset + (offset - 1) / 4
            }

            override fun transformedToOriginal(offset: Int): Int {
                return (offset - offset / 5).coerceIn(0, raw.length)
            }
        }

        return TransformedText(AnnotatedString(formatted), mapping)
    }
}

class ExpiryTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val formatted = if (raw.length > 2) {
            raw.take(2) + "/" + raw.drop(2)
        } else {
            raw
        }

        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                return if (offset <= 2) offset else offset + 1
            }

            override fun transformedToOriginal(offset: Int): Int {
                return (if (offset <= 2) offset else offset - 1)
                    .coerceIn(0, raw.length)
            }
        }

        return TransformedText(AnnotatedString(formatted), mapping)
    }
}

internal fun sanitizeExpiryInput(input: String): String {
    val result = StringBuilder()

    for (char in input.filter { it.isDigit() }) {
        if (result.length >= 4) break

        when (result.length) {
            0 -> if (char in '2'..'9') {
                result.append('0').append(char)
            } else {
                result.append(char)
            }

            1 -> {
                val validMonthDigit = if (result[0] == '0') char in '1'..'9' else char in '0'..'2'
                if (validMonthDigit) result.append(char)
            }

            else -> result.append(char)
        }
    }

    return result.toString()
}