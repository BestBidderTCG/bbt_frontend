package com.gps_g6.bestbiddertcg.feature.notification.data.fcm

import com.google.firebase.messaging.FirebaseMessaging
import com.gps_g6.bestbiddertcg.feature.notification.domain.port.FcmTokenProvider
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class FirebaseTokenProvider : FcmTokenProvider {

    override suspend fun getToken(): String =
        suspendCancellableCoroutine { continuation ->
            FirebaseMessaging.getInstance().token
                .addOnSuccessListener { token ->
                    if (continuation.isActive) {
                        continuation.resume(token)
                    }
                }
                .addOnFailureListener { exception ->
                    if (continuation.isActive) {
                        continuation.resumeWithException(exception)
                    }
                }
        }
}