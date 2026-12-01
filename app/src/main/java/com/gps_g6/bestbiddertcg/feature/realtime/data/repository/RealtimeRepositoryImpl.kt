package com.gps_g6.bestbiddertcg.feature.realtime.data.repository

import android.util.Log
import com.gps_g6.bestbiddertcg.feature.realtime.domain.model.RealtimeEvent
import com.gps_g6.bestbiddertcg.feature.realtime.domain.model.RealtimeEventType
import com.gps_g6.bestbiddertcg.feature.realtime.domain.repository.RealtimeRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.flow.update
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.sse.EventSource
import okhttp3.sse.EventSourceListener
import okhttp3.sse.EventSources
import java.io.IOException
import java.util.concurrent.atomic.AtomicBoolean

class RealtimeRepositoryImpl(
    private val client: OkHttpClient,
    private val url: String
) : RealtimeRepository {

    private val json = Json {
        ignoreUnknownKeys = true
    }

    private val _connectionGeneration = MutableStateFlow(0L)

    override val connectionGeneration: StateFlow<Long> =
        _connectionGeneration.asStateFlow()

    override fun observeEvents(): Flow<RealtimeEvent> =
        callbackFlow {
            val request = Request.Builder()
                .url(url)
                .header("Accept", "text/event-stream")
                .build()

            val cancelled = AtomicBoolean(false)

            val listener = object : EventSourceListener() {

                override fun onOpen(
                    eventSource: EventSource,
                    response: Response
                ) {
                    if (cancelled.get()) return

                    _connectionGeneration.update { it + 1 }

                    Log.d(
                        TAG,
                        "SSE connected. Generation: ${_connectionGeneration.value}"
                    )
                }

                override fun onEvent(
                    eventSource: EventSource,
                    id: String?,
                    type: String?,
                    data: String
                ) {
                    val eventType = RealtimeEventType.fromValue(type)

                    if (eventType == null) {
                        Log.w(TAG, "Unknown SSE event: $type")
                        return
                    }

                    try {
                        val payload = json.parseToJsonElement(data)
                            .jsonObject
                            .mapNotNull { (key, value) ->
                                when (value) {
                                    JsonNull -> null
                                    is JsonPrimitive ->
                                        key to value.content
                                    else -> null
                                }
                            }
                            .toMap()

                        trySend(
                            RealtimeEvent(
                                type = eventType,
                                data = payload
                            )
                        )
                    } catch (e: Exception) {
                        Log.e(TAG, "Invalid SSE payload", e)
                    }
                }

                override fun onClosed(eventSource: EventSource) {
                    Log.d(TAG, "SSE connection closed")
                    close(IOException("SSE connection closed"))
                }

                override fun onFailure(
                    eventSource: EventSource,
                    t: Throwable?,
                    response: Response?
                ) {
                    if (cancelled.get()) {
                        Log.d(TAG, "SSE connection closed intentionally")
                        return
                    }

                    val status = response?.code

                    Log.e(
                        TAG,
                        "SSE connection failed. HTTP status: $status",
                        t
                    )

                    if (status == 401 || status == 403) {
                        close(SseAuthenticationException(status))
                    } else {
                        close(t ?: IOException("SSE connection failed"))
                    }
                }
            }

            val source = EventSources.createFactory(client)
                .newEventSource(request, listener)

            awaitClose {
                cancelled.set(true)
                Log.d(TAG, "SSE observation cancelled; closing connection")
                source.cancel()
            }
        }.retryWhen { cause, attempt ->
            if (cause is SseAuthenticationException) {
                Log.w(TAG, "SSE stopped due to authentication failure")
                return@retryWhen false
            }

            Log.w(
                TAG,
                "SSE reconnecting after failure ${attempt + 1}",
                cause
            )

            delay((attempt + 1).coerceAtMost(6) * 1_000L)
            true
        }

    companion object {
        private const val TAG = "BestBidderSSE"
    }
}

private class SseAuthenticationException(
    status: Int
) : IOException("SSE authentication failed: HTTP $status")