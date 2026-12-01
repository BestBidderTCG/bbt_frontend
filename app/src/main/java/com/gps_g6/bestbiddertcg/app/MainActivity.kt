package com.gps_g6.bestbiddertcg.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.gps_g6.bestbiddertcg.app.navigation.AppNavigation
import com.gps_g6.bestbiddertcg.core.network.NetworkModule
import com.gps_g6.bestbiddertcg.core.ui.theme.BestBidderTCGTheme
import com.gps_g6.bestbiddertcg.feature.notification.domain.model.NotificationDestination
import com.gps_g6.bestbiddertcg.feature.notification.domain.model.NotificationDestinationParser
import com.gps_g6.bestbiddertcg.feature.notification.presentation.NotificationChannelManager

class MainActivity : ComponentActivity() {

    private var pendingNotificationDestination
            by mutableStateOf<NotificationDestination?>(null)

    private val notificationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            // El usuario puede aceptar o rechazar el permiso.
            // La aplicación seguirá funcionando en ambos casos.
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        handleNotificationIntent(intent)

        NotificationChannelManager.createChannel(this)

        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(
                Manifest.permission.POST_NOTIFICATIONS
            )
        }

        NetworkModule.initialize(applicationContext)

        WindowCompat.setDecorFitsSystemWindows(window, false)

        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
        setContent {
            BestBidderTCGTheme {
                AppNavigation(
                    notificationDestination = pendingNotificationDestination,
                    onNotificationHandled = {
                        pendingNotificationDestination = null
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationIntent(intent)
    }

    private fun handleNotificationIntent(intent: Intent?) {
        val data = intent?.extras
            ?.keySet()
            ?.mapNotNull { key ->
                intent.getStringExtra(key)?.let { value ->
                    key to value
                }
            }
            ?.toMap()
            .orEmpty()

        val destination = NotificationDestinationParser.parse(data)

        if (destination != null) {
            pendingNotificationDestination = destination
        }
    }
}