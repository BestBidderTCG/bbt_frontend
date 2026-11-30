package com.gps_g6.bestbiddertcg.feature.auction.presentation.bid

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

internal fun parseBidErrorMessage(rawBody: String?): String? {
    if (rawBody.isNullOrBlank()) return null

    val body = try {
        Json.parseToJsonElement(rawBody) as? JsonObject
    } catch (exception: SerializationException) {
        null
    } ?: return null

    val message = body.stringValue("message")
    if (message != null) return message

    return if (body.size == 1) body.stringValue("error") else null
}

private fun JsonObject.stringValue(key: String): String? =
    (this[key] as? JsonPrimitive)
        ?.takeIf { it.isString }
        ?.content
        ?.takeIf { it.isNotBlank() }